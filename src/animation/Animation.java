package animation;

import graphics.BoardGeometry;
import graphics.PieceRenderer;
import model.Position;

import java.awt.Graphics2D;
import java.util.Collections;
import java.util.Set;

/**
 * Hợp đồng chung cho mọi hiệu ứng. {@link AnimationManager} chỉ làm việc qua interface này
 * nên thêm hiệu ứng mới không cần sửa manager (Open/Closed).
 */
public interface Animation {

    /** Gọi đúng một lần khi animation được thêm vào manager. */
    void start(long nowMillis);

    /** Cập nhật trạng thái theo thời gian thực. */
    void update(long nowMillis);

    boolean isFinished();

    /**
     * Animation "bền": sau khi chạy xong vẫn giữ khung hình cuối
     * (ví dụ Vua đổ khi chiếu hết) cho tới khi bị xóa.
     */
    default boolean isPersistent() {
        return false;
    }

    /** Còn cần vẽ lại liên tục không (false thì manager có thể dừng timer để tiết kiệm CPU). */
    default boolean needsFrames() {
        return !isFinished();
    }

    /**
     * Các ô mà bàn cờ KHÔNG được vẽ quân tĩnh vì animation đang tự vẽ quân ở đó
     * (ví dụ ô đích của quân đang bay tới).
     */
    default Set<Position> hiddenSquares() {
        return Collections.emptySet();
    }

    /**
     * Animation "chặn": gắn với trạng thái bàn cờ hiện tại, cần xóa khi có nước đi mới.
     * Các hiệu ứng trang trí thuần túy (hạt sáng) trả về false để chạy nốt.
     */
    default boolean isBoundToPosition() {
        return true;
    }

    RenderLayer layer();

    void render(Graphics2D g, BoardGeometry geometry, PieceRenderer pieces);
}
