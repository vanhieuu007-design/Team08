package controller;

import animation.AnimationManager;
import animation.CaptureAnimation;
import animation.CheckAnimation;
import animation.CheckmateAnimation;
import animation.FadeInAnimation;
import animation.GameOverBannerAnimation;
import animation.IntroAnimation;
import animation.MoveAnimation;
import animation.PromotionAnimation;
import animation.SelectionAnimation;
import audio.SoundEffect;
import audio.SoundManager;
import graphics.UiFonts;
import logic.Game;
import logic.GameStatus;
import logic.MoveRecord;
import model.Move;
import model.Piece;
import model.PieceColor;
import model.PieceType;
import model.Position;
import model.ReadableBoard;

import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Cầu nối giữa người chơi và ván cờ (MVC - Controller):
 * <ul>
 *     <li>Nhận sự kiện chuột đã được UI quy đổi thành ô cờ,</li>
 *     <li>Quản lý trạng thái tương tác: quân đang chọn, kéo-thả, chờ chọn quân phong cấp,</li>
 *     <li>Gọi {@link Game} để thực hiện / hoàn tác nước đi (Game tự kiểm tra luật),</li>
 *     <li>Kích hoạt animation và âm thanh tương ứng với kết quả nước đi.</li>
 * </ul>
 */
public class GameController {

    private static final double DRAG_THRESHOLD_PX = 5;
    private static final Color SELECT_COLOR = new Color(255, 214, 102);

    private final Game game;
    private final AnimationManager animations;
    private final SoundManager sounds;
    private ChessView view;

    // ---- trạng thái tương tác
    private Position selected;
    private Map<Position, List<Move>> targets = Collections.emptyMap();
    private Position hover;
    private boolean flipped;
    private long selectionTime;

    // kéo-thả
    private Position pressSquare;
    private double pressX;
    private double pressY;
    private boolean dragging;
    private double dragX;
    private double dragY;
    private boolean deselectOnRelease;

    // phong cấp đang chờ chọn
    private List<Move> pendingPromotion;

    // Đồng hồ cờ: 0 = thường (không giới hạn), 3 = chớp, 10 = nhanh.
    private int timeMinutes;
    private final long[] remainingMillis = new long[2]; // 0 = Trắng, 1 = Đen
    private long lastClockTick;
    private boolean timeExpired;
    private final Timer clockTimer = new Timer(200, e -> updateClock());

    public GameController(Game game, AnimationManager animations, SoundManager sounds) {
        this.game = game;
        this.animations = animations;
        this.sounds = sounds;
    }

    public void setView(ChessView view) {
        this.view = view;
    }

    // ================================================================== sự kiện chuột

    /** Nhấn chuột tại ô {@code square} (null nếu ngoài bàn cờ), tọa độ pixel (x, y). */
    public void onPress(Position square, double x, double y) {
        if (pendingPromotion != null) {
            return; // UI xử lý click vào bảng chọn quân phong cấp
        }
        if (game.isGameOver() || timeExpired) {
            if (game.isGameOver()) dismissGameOverBanner();
            return;
        }
        pressSquare = null;
        dragging = false;
        deselectOnRelease = false;
        if (square == null) {
            clearSelection();
            return;
        }

        // 1. Đã chọn quân và click vào ô đích hợp lệ -> đi quân
        if (selected != null && targets.containsKey(square)) {
            attemptMove(targets.get(square), true);
            return;
        }

        // 2. Click vào quân của phe đang đi -> chọn (hoặc chuẩn bị bỏ chọn)
        Piece piece = game.getBoard().getPiece(square);
        if (piece != null && piece.getColor() == game.getTurn()) {
            if (square.equals(selected)) {
                deselectOnRelease = true;
            } else {
                select(square);
            }
            pressSquare = square;
            pressX = x;
            pressY = y;
            return;
        }

        // 3. Click ra chỗ khác -> bỏ chọn
        clearSelection();
    }

    public void onDrag(double x, double y) {
        if (pressSquare == null || pendingPromotion != null) {
            return;
        }
        if (!dragging && Math.hypot(x - pressX, y - pressY) > DRAG_THRESHOLD_PX) {
            dragging = true;
            deselectOnRelease = false;
        }
        if (dragging) {
            dragX = x;
            dragY = y;
            repaint();
        }
    }

    public void onRelease(Position square) {
        if (pendingPromotion != null) {
            return;
        }
        if (dragging) {
            dragging = false;
            if (square != null && targets.containsKey(square)) {
                attemptMove(targets.get(square), false);
            } else if (square != null && !square.equals(pressSquare)) {
                sounds.play(SoundEffect.ILLEGAL);
            }
            pressSquare = null;
            repaint();
            return;
        }
        if (deselectOnRelease && square != null && square.equals(selected)) {
            clearSelection();
        }
        pressSquare = null;
        deselectOnRelease = false;
    }

    public void onHover(Position square) {
        if (square == null ? hover != null : !square.equals(hover)) {
            hover = square;
            repaint();
        }
    }

    // ================================================================== chọn quân

    private void select(Position square) {
        selected = square;
        selectionTime = AnimationManager.now();
        Map<Position, List<Move>> map = new LinkedHashMap<>();
        for (Move m : game.getLegalMoves(square)) {
            map.computeIfAbsent(m.getTo(), k -> new ArrayList<>()).add(m);
        }
        targets = map;
        animations.add(new SelectionAnimation(square, SELECT_COLOR));
        sounds.play(SoundEffect.SELECT);
        repaint();
    }

    private void clearSelection() {
        selected = null;
        targets = Collections.emptyMap();
        dragging = false;
        pressSquare = null;
        repaint();
    }

    // ================================================================== nước đi

    /** Các nước cùng ô đích: 1 nước thường, hoặc 4 nước phong cấp cần người chơi chọn. */
    private void attemptMove(List<Move> candidates, boolean animate) {
        if (candidates.size() > 1 && candidates.get(0).isPromotion()) {
            pendingPromotion = new ArrayList<>(candidates);
            dragging = false;
            pressSquare = null;
            repaint();
            return;
        }
        perform(candidates.get(0), animate);
    }

    /** Người chơi chọn quân phong cấp từ bảng chọn. */
    public void choosePromotion(PieceType type) {
        if (pendingPromotion == null) {
            return;
        }
        for (Move m : pendingPromotion) {
            if (m.getPromotion() == type) {
                pendingPromotion = null;
                perform(m, true);
                return;
            }
        }
    }

    public void cancelPromotion() {
        if (pendingPromotion != null) {
            pendingPromotion = null;
            clearSelection();
        }
    }

    private void perform(Move move, boolean animate) {
        if (timeMinutes > 0) updateClock();
        if (timeExpired) return;
        animations.clearPositionBound();
        MoveRecord record = game.makeMove(move);
        lastClockTick = System.currentTimeMillis();
        if (game.isGameOver()) clockTimer.stop();
        Move m = record.getMove();
        clearSelection();

        long travel = animate ? MoveAnimation.DEFAULT_DURATION : 0;
        Piece piece = m.getPiece();

        if (animate) {
            animations.add(new MoveAnimation(piece.getType(), piece.getColor(), m.getFrom(), m.getTo()));
        }
        // Quân bị ăn thêm SAU để vẽ đè lên: người chơi thấy rõ nó thu nhỏ, mờ dần và bị hất ra
        if (m.isCapture()) {
            Piece victim = m.getCaptured();
            long captureDelay = animate ? (long) (travel * 0.45) : 0;
            animations.add(new CaptureAnimation(victim.getType(), victim.getColor(),
                    m.getCapturedSquare(), m.getFrom(), captureDelay));
        }
        if (m.isCastling()) {
            animations.add(new MoveAnimation(PieceType.ROOK, piece.getColor(), m.getRookFrom(), m.getRookTo(),
                    animate ? 60 : 0, MoveAnimation.DEFAULT_DURATION));
        }
        if (m.isPromotion()) {
            animations.add(new PromotionAnimation(m.getTo(), piece.getColor(), m.getPromotion(), travel));
        }
        addStatusEffects(record.getStatusAfter(), travel + (m.isPromotion() ? 250 : 0));
        playMoveSound(record, travel);
        repaint(); // bảng thông tin tự cập nhật qua GameListener (Observer)
    }

    private void addStatusEffects(GameStatus status, long delay) {
        if (status == GameStatus.CHECK) {
            game.getCheckedKingSquare().ifPresent(k ->
                    animations.add(new CheckAnimation(k, game.getTurn(), delay)));
        } else if (status == GameStatus.CHECKMATE) {
            game.getCheckedKingSquare().ifPresent(k ->
                    animations.add(new CheckmateAnimation(k, game.getTurn(), delay + 120)));
            addGameOverBanner(delay + 900);
        } else if (status.isDraw()) {
            addGameOverBanner(delay + 300);
        }
    }

    /** Banner kết thúc ván dựa trên trạng thái hiện tại của Game. */
    private void addGameOverBanner(long delay) {
        GameStatus status = game.getStatus();
        Font titleFont = UiFonts.serif(Font.BOLD, 40f);
        Font textFont = UiFonts.sans(Font.PLAIN, 16f);
        if (status == GameStatus.CHECKMATE) {
            PieceColor winner = game.getWinner().orElse(PieceColor.WHITE);
            String score = winner == PieceColor.WHITE ? "1 - 0" : "0 - 1";
            animations.add(new GameOverBannerAnimation("CHECKMATE", winner.displayName() + " wins  \u00B7  " + score,
                    new Color(0xD4AF37), titleFont, textFont, delay));
        } else if (status.isDraw()) {
            animations.add(new GameOverBannerAnimation("DRAW", status.description() + "  \u00B7  \u00BD - \u00BD",
                    new Color(0xC9C2B0), titleFont, textFont, delay));
        }
    }

    /** Âm thanh "chạm bàn" đúng lúc quân tới ô đích, sau đó là âm báo chiếu / kết thúc. */
    private void playMoveSound(MoveRecord record, long travel) {
        Move m = record.getMove();
        GameStatus status = record.getStatusAfter();
        SoundEffect landing;
        if (m.isPromotion()) {
            landing = SoundEffect.PROMOTE;
        } else if (m.isCastling()) {
            landing = SoundEffect.CASTLE;
        } else if (m.isCapture()) {
            landing = SoundEffect.CAPTURE;
        } else {
            landing = SoundEffect.MOVE;
        }
        long landAt = (long) (travel * 0.9);
        if (status == GameStatus.CHECK) {
            playLater(SoundEffect.CHECK, landAt);
        } else {
            playLater(landing, landAt);
        }
        if (status.isGameOver()) {
            playLater(SoundEffect.GAME_END, landAt + 650);
        }
    }

    private void playLater(SoundEffect effect, long delayMs) {
        if (effect == null) {
            return;
        }
        if (delayMs <= 0) {
            sounds.play(effect);
            return;
        }
        Timer t = new Timer((int) delayMs, e -> sounds.play(effect));
        t.setRepeats(false);
        t.start();
    }

    // ================================================================== lệnh từ nút bấm

    public void undo() {
        if (timeExpired) return;
        if (timeMinutes > 0) updateClock();
        if (timeExpired) return;
        if (pendingPromotion != null) {
            cancelPromotion();
            return;
        }
        Optional<MoveRecord> undone = game.undo();
        lastClockTick = System.currentTimeMillis();
        if (undone.isEmpty()) {
            sounds.play(SoundEffect.ILLEGAL);
            return;
        }
        animations.clearAll();
        clearSelection();
        Move m = undone.get().getMove();
        Piece piece = m.getPiece();
        long d = MoveAnimation.DEFAULT_DURATION;
        animations.add(new MoveAnimation(piece.getType(), piece.getColor(), m.getTo(), m.getFrom(), 0, d));
        if (m.isCastling()) {
            animations.add(new MoveAnimation(PieceType.ROOK, piece.getColor(), m.getRookTo(), m.getRookFrom(), 40, d));
        }
        if (m.isCapture()) {
            Piece victim = m.getCaptured();
            animations.add(new FadeInAnimation(victim.getType(), victim.getColor(), m.getCapturedSquare(), d / 3, d + 80));
        }
        if (game.getStatus() == GameStatus.CHECK) {
            game.getCheckedKingSquare().ifPresent(k -> animations.add(new CheckAnimation(k, game.getTurn(), d)));
        }
        playLater(SoundEffect.MOVE, (long) (d * 0.85));
        repaint(); // bảng thông tin tự cập nhật qua GameListener (Observer)
    }

    /** Ván mới: reset + hiệu ứng xếp quân. */
    public void newGame() {
        clockTimer.stop();
        remainingMillis[0] = remainingMillis[1] = timeMinutes * 60_000L;
        timeExpired = false;
        pendingPromotion = null;
        game.reset();
        lastClockTick = System.currentTimeMillis();
        if (timeMinutes > 0) clockTimer.start();
        animations.clearAll();
        clearSelection();
        List<IntroAnimation.Entry> entries = new ArrayList<>();
        ReadableBoard board = game.getBoard();
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Piece p = board.getPiece(f, r);
                if (p != null) {
                    entries.add(new IntroAnimation.Entry(Position.of(f, r), p.getType(), p.getColor()));
                }
            }
        }
        animations.add(new IntroAnimation(entries));
        playLater(SoundEffect.GAME_START, 120);
        repaint(); // bảng thông tin tự cập nhật qua GameListener (Observer)
    }


    /** Chọn chế độ thời gian cho ván mới: thường (0), nhanh (10), chớp (3). */
    public void setTimeControl(int minutes) {
        timeMinutes = (minutes == 3 || minutes == 10) ? minutes : 0;
        remainingMillis[0] = remainingMillis[1] = timeMinutes * 60_000L;
        timeExpired = false;
        clockTimer.stop();
        lastClockTick = System.currentTimeMillis();
        refresh();
    }

    public long getRemainingMillis(PieceColor color) {
        return remainingMillis[color == PieceColor.WHITE ? 0 : 1];
    }

    public String getClockText(PieceColor color) {
        if (timeMinutes == 0) return "";
        long millis = getRemainingMillis(color);
        long totalSeconds = Math.max(0, (millis + 999) / 1000);
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    private void updateClock() {
        if (timeMinutes == 0 || timeExpired || game.isGameOver()) return;
        long now = System.currentTimeMillis();
        int index = game.getTurn() == PieceColor.WHITE ? 0 : 1;
        remainingMillis[index] = Math.max(0, remainingMillis[index] - Math.max(0, now - lastClockTick));
        lastClockTick = now;
        if (remainingMillis[index] == 0) {
            timeExpired = true;
            clockTimer.stop();
            if (view != null) view.onTimeExpired(game.getTurn());
        }
        refresh();
    }

    public void flipBoard() {
        flipped = !flipped;
        refresh();
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
        refresh();
    }

    public void toggleSound() {
        sounds.setEnabled(!sounds.isEnabled());
        refresh();
    }

    /** Click khi ván đã kết thúc: ẩn banner để xem bàn cờ, click lần nữa để hiện lại. */
    private void dismissGameOverBanner() {
        if (!animations.removeIf(a -> a instanceof GameOverBannerAnimation)) {
            addGameOverBanner(0);
        }
    }

    private void repaint() {
        if (view != null) {
            view.repaintBoard();
        }
    }

    private void refresh() {
        if (view != null) {
            view.repaintBoard();
            view.refreshInfo();
        }
    }

    // ================================================================== truy vấn cho UI (chỉ đọc)


    /** Applies an engine move through the same legal-move and animation pipeline as a human move. */
    public boolean playUci(String uci) {
        if (uci == null || uci.length() < 4 || game.isGameOver() || timeExpired) return false;
        try {
            Position from = Position.fromAlgebraic(uci.substring(0, 2));
            Position to = Position.fromAlgebraic(uci.substring(2, 4));
            PieceType promotion = uci.length() >= 5 ? PieceType.fromSymbol(uci.charAt(4)) : null;
            Optional<Move> move = game.findLegalMove(from, to, promotion);
            if (!move.isPresent()) return false;
            perform(move.get(), true);
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /** Loads a curated training position while resetting interaction, clocks and animations. */
    public void loadPosition(String fen) {
        clockTimer.stop();
        timeExpired = false;
        pendingPromotion = null;
        remainingMillis[0] = remainingMillis[1] = 0;
        game.loadFen(fen);
        animations.clearAll();
        clearSelection();
        repaint();
        if (view != null) view.refreshInfo();
    }

    public Game getGame() {
        return game;
    }

    public Position getSelected() {
        return selected;
    }

    /** Thời điểm (ms) chọn quân - UI dùng để tạo hiệu ứng các chấm nước đi "nở" ra. */
    public long getSelectionTime() {
        return selectionTime;
    }

    /** Các ô đích hợp lệ của quân đang chọn. */
    public Map<Position, List<Move>> getTargets() {
        return Collections.unmodifiableMap(targets);
    }

    public Position getHover() {
        return hover;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public boolean isDragging() {
        return dragging;
    }

    public double getDragX() {
        return dragX;
    }

    public double getDragY() {
        return dragY;
    }

    /** Ô của quân đang được kéo (null nếu không kéo). */
    public Position getDragSource() {
        return dragging ? selected : null;
    }

    public boolean isPromotionPending() {
        return pendingPromotion != null;
    }

    public Position getPromotionSquare() {
        return pendingPromotion == null ? null : pendingPromotion.get(0).getTo();
    }

    public Position getPromotionFrom() {
        return pendingPromotion == null ? null : pendingPromotion.get(0).getFrom();
    }

    public PieceColor getPromotionColor() {
        return pendingPromotion == null ? null : pendingPromotion.get(0).getPiece().getColor();
    }

    public boolean isSoundEnabled() {
        return sounds.isEnabled();
    }

    public boolean isAnimating() {
        return animations.isBusy();
    }

    public AnimationManager getAnimations() {
        return animations;
    }

    /** Có phải animation đang hiển thị banner kết thúc không. */
    public boolean isBannerVisible() {
        return animations.contains(a -> a instanceof GameOverBannerAnimation);
    }
}
