package controller;

/**
 * Những gì Controller cần từ tầng giao diện. Controller chỉ phụ thuộc vào interface này,
 * không phụ thuộc vào lớp Swing cụ thể (Dependency Inversion) - dễ thay UI hoặc test.
 */
public interface ChessView {

    /** Vẽ lại bàn cờ. */
    void repaintBoard();

    /** Cập nhật bảng thông tin (lượt, trạng thái, lịch sử, quân bị ăn). */
    void refreshInfo();

    /** Được gọi khi đồng hồ của một bên về 0. */
    default void onTimeExpired(model.PieceColor loser) { }
}
