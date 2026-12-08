package logic;

import model.Board;
import model.FenParser;
import model.Move;
import model.Piece;
import model.PieceColor;
import model.PieceType;
import model.Position;
import model.ReadableBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Quản lý vòng đời của MỘT ván cờ: bàn cờ, lượt đi, lịch sử, trạng thái,
 * đồng hồ 50 nước, undo và reset. Đây là "model của ván cờ" - hoàn toàn độc lập với UI.
 * <p>
 * Quan hệ: Game <b>sở hữu</b> (composition) Board, MoveHistory; <b>sử dụng</b>
 * MoveValidator và GameStatusEvaluator để áp dụng luật.
 */
public class Game {

    private final MoveValidator validator;
    private final GameStatusEvaluator evaluator;
    private final MoveHistory history = new MoveHistory();
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();

    private Board board;
    private PieceColor turn;
    private GameStatus status;
    private GameStatus initialStatus;
    private int halfmoveClock;
    private int fullmoveNumber;
    private List<Move> currentLegalMoves = Collections.emptyList();

    public Game() {
        this(new MoveValidator());
    }

    public Game(MoveValidator validator) {
        this.validator = validator;
        this.evaluator = new GameStatusEvaluator(validator);
        loadFen(FenParser.START_FEN, false);
    }

    // ------------------------------------------------------------ vòng đời

    /** Bắt đầu lại từ thế khai cuộc chuẩn. */
    public void reset() {
        loadFen(FenParser.START_FEN, true);
    }

    /** Nạp một thế cờ bất kỳ từ FEN. */
    public void loadFen(String fen) {
        loadFen(fen, true);
    }

    private void loadFen(String fen, boolean notify) {
        FenParser.FenPosition pos = FenParser.parse(fen);
        board = pos.board();
        turn = pos.sideToMove();
        halfmoveClock = pos.halfmoveClock();
        fullmoveNumber = pos.fullmoveNumber();
        history.reset(PositionKey.of(board, turn, validator));
        status = evaluator.evaluate(board, turn, halfmoveClock, 1);
        initialStatus = status;
        recomputeLegalMoves();
        if (notify) {
            listeners.forEach(GameListener::onGameReset);
        }
    }

    // ------------------------------------------------------------ nước đi

    /** Các nước hợp lệ của quân tại {@code from} (rỗng nếu ván đã kết thúc hoặc không phải lượt). */
    public List<Move> getLegalMoves(Position from) {
        List<Move> result = new ArrayList<>();
        for (Move m : currentLegalMoves) {
            if (m.getFrom().equals(from)) {
                result.add(m);
            }
        }
        return result;
    }

    public List<Move> getAllLegalMoves() {
        return Collections.unmodifiableList(currentLegalMoves);
    }

    /** Tìm nước hợp lệ khớp (from, to, promotion). */
    public Optional<Move> findLegalMove(Position from, Position to, PieceType promotion) {
        for (Move m : currentLegalMoves) {
            if (m.matches(from, to, promotion)) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }

    /**
     * Thực hiện nước đi. Nước đi được đối chiếu với danh sách nước hợp lệ,
     * nên mọi nước sai luật đều bị từ chối.
     *
     * @throws IllegalArgumentException nếu nước đi không hợp lệ
     */
    public MoveRecord makeMove(Move requested) {
        Move move = findLegalMove(requested.getFrom(), requested.getTo(), requested.getPromotion())
                .orElseThrow(() -> new IllegalArgumentException("Nước đi không hợp lệ: " + requested));

        List<Move> legalBefore = currentLegalMoves;
        int previousHalfmove = halfmoveClock;
        PieceColor mover = turn;
        int moveNumber = fullmoveNumber;

        board.makeMove(move);

        boolean resetsClock = move.isCapture() || move.getPiece().getType() == PieceType.PAWN;
        halfmoveClock = resetsClock ? 0 : halfmoveClock + 1;
        if (mover == PieceColor.BLACK) {
            fullmoveNumber++;
        }
        turn = mover.opposite();

        String key = PositionKey.of(board, turn, validator);
        int repetitions = history.countOccurrences(key) + 1;
        status = evaluator.evaluate(board, turn, halfmoveClock, repetitions);

        String san = SanFormatter.format(move, legalBefore, status);
        MoveRecord record = new MoveRecord(move, san, mover, moveNumber, previousHalfmove, key, status);
        history.push(record);
        recomputeLegalMoves();

        listeners.forEach(l -> l.onMoveMade(record));
        return record;
    }

    /** Hoàn tác nước đi gần nhất. */
    public Optional<MoveRecord> undo() {
        Optional<MoveRecord> popped = history.pop();
        popped.ifPresent(record -> {
            board.undoMove(record.getMove());
            turn = record.getColor();
            halfmoveClock = record.getPreviousHalfmoveClock();
            fullmoveNumber = record.getMoveNumber();
            status = history.last().map(MoveRecord::getStatusAfter).orElse(initialStatus);
            recomputeLegalMoves();
            listeners.forEach(l -> l.onMoveUndone(record));
        });
        return popped;
    }

    private void recomputeLegalMoves() {
        currentLegalMoves = status.isGameOver()
                ? Collections.emptyList()
                : validator.allLegalMoves(board, turn);
    }

    // ------------------------------------------------------------ truy vấn

    /** Bàn cờ chỉ đọc - UI không thể thay đổi trực tiếp. */
    public ReadableBoard getBoard() {
        return board;
    }

    public PieceColor getTurn() {
        return turn;
    }

    public GameStatus getStatus() {
        return status;
    }

    public boolean isGameOver() {
        return status.isGameOver();
    }

    /** Người thắng (chỉ khi chiếu hết), ngược lại Optional.empty(). */
    public Optional<PieceColor> getWinner() {
        return status == GameStatus.CHECKMATE ? Optional.of(turn.opposite()) : Optional.empty();
    }

    /** Ô của Vua đang bị chiếu (nếu có). */
    public Optional<Position> getCheckedKingSquare() {
        return status.isKingAttacked() ? Optional.ofNullable(board.findKing(turn)) : Optional.empty();
    }

    public MoveHistory getHistory() {
        return history;
    }

    public Optional<MoveRecord> getLastMove() {
        return history.last();
    }

    public int getHalfmoveClock() {
        return halfmoveClock;
    }

    public int getFullmoveNumber() {
        return fullmoveNumber;
    }

    public boolean canUndo() {
        return !history.isEmpty();
    }

    /** Các quân thuộc phe {@code color} đã bị ăn, theo thứ tự. */
    public List<Piece> getCapturedPieces(PieceColor color) {
        List<Piece> result = new ArrayList<>();
        for (MoveRecord r : history.getRecords()) {
            Piece captured = r.getMove().getCaptured();
            if (captured != null && captured.getColor() == color) {
                result.add(captured);
            }
        }
        return result;
    }

    /** Chênh lệch vật chất (Trắng - Đen) theo giá trị quy ước. */
    public int getMaterialBalance() {
        int balance = 0;
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Piece p = board.getPiece(Position.of(f, r));
                if (p != null) {
                    balance += p.getColor() == PieceColor.WHITE ? p.getType().value() : -p.getType().value();
                }
            }
        }
        return balance;
    }

    /** Chuỗi FEN đầy đủ của thế cờ hiện tại. */
    public String toFen() {
        String key = PositionKey.of(board, turn, validator);
        return key + " " + halfmoveClock + " " + fullmoveNumber;
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }
}
