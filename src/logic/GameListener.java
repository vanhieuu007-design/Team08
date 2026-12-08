package logic;

/**
 * Observer nhận thông báo khi ván cờ thay đổi.
 * Tầng UI đăng ký listener để tự cập nhật mà Game không cần biết gì về UI.
 * Các phương thức có cài đặt mặc định rỗng để lớp cài đặt chỉ override cái cần.
 */
public interface GameListener {

    default void onMoveMade(MoveRecord record) {
    }

    default void onMoveUndone(MoveRecord record) {
    }

    default void onGameReset() {
    }
}
