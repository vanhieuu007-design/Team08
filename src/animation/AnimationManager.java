package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.Position;

import javax.swing.Timer;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Quản lý toàn bộ animation đang chạy:
 * <ul>
 *     <li>Một {@link javax.swing.Timer} ~60 FPS chạy trên Event Dispatch Thread,
 *         nên không cần đồng bộ hóa luồng với code vẽ.</li>
 *     <li>Timer tự dừng khi không còn animation cần vẽ (không tốn CPU khi đứng yên).</li>
 *     <li>Cho bàn cờ biết ô nào đang bị animation "chiếm" để không vẽ trùng quân.</li>
 * </ul>
 */
public class AnimationManager {

    private static final int FRAME_MS = 15; // ~60+ FPS

    private final List<Animation> animations = new ArrayList<>();
    private final Runnable repaintCallback;
    private final Timer timer;

    public AnimationManager(Runnable repaintCallback) {
        this.repaintCallback = repaintCallback;
        this.timer = new Timer(FRAME_MS, e -> tick());
        this.timer.setCoalesce(true);
    }

    public static long now() {
        return System.nanoTime() / 1_000_000L;
    }

    public void add(Animation animation) {
        animation.start(now());
        animations.add(animation);
        if (!timer.isRunning()) {
            timer.start();
        }
        repaintCallback.run();
    }

    /** Xóa mọi animation gắn với thế cờ cũ (gọi trước khi thực hiện nước đi mới). */
    public void clearPositionBound() {
        animations.removeIf(Animation::isBoundToPosition);
        repaintCallback.run();
    }

    /** Xóa các animation thỏa điều kiện (ví dụ: ẩn banner kết thúc ván). */
    public boolean removeIf(java.util.function.Predicate<Animation> filter) {
        boolean removed = animations.removeIf(filter);
        if (removed) {
            repaintCallback.run();
        }
        return removed;
    }

    /** Có animation thỏa điều kiện không. */
    public boolean contains(java.util.function.Predicate<Animation> filter) {
        return animations.stream().anyMatch(filter);
    }

    /** Xóa toàn bộ animation (undo, ván mới). */
    public void clearAll() {
        animations.clear();
        repaintCallback.run();
    }

    /** Có animation di chuyển quân nào đang chạy không. */
    public boolean isBusy() {
        for (Animation a : animations) {
            if (!a.isFinished() && !a.hiddenSquares().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean isSquareHidden(Position position) {
        for (Animation a : animations) {
            if (a.hiddenSquares().contains(position)) {
                return true;
            }
        }
        return false;
    }

    public Set<Position> hiddenSquares() {
        Set<Position> result = new HashSet<>();
        for (Animation a : animations) {
            result.addAll(a.hiddenSquares());
        }
        return result;
    }

    public void render(Graphics2D g, BoardGeometry geometry, PieceRenderer pieces, RenderLayer layer) {
        for (Animation a : animations) {
            if (a.layer() == layer) {
                a.render(g, geometry, pieces);
            }
        }
    }

    private void tick() {
        long t = now();
        boolean needsFrames = false;
        Iterator<Animation> it = animations.iterator();
        while (it.hasNext()) {
            Animation a = it.next();
            a.update(t);
            if (a.isFinished() && !a.isPersistent()) {
                it.remove();
            } else if (a.needsFrames()) {
                needsFrames = true;
            }
        }
        repaintCallback.run();
        if (!needsFrames) {
            timer.stop();
        }
    }
}
