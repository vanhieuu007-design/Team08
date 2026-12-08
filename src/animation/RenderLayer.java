package animation;

/**
 * Lớp vẽ của animation, theo thứ tự từ dưới lên.
 */
public enum RenderLayer {
    /** Dưới quân cờ: hiệu ứng trên mặt ô (vòng sáng chọn quân, cảnh báo chiếu). */
    UNDER_PIECES,
    /** Trên quân cờ: quân đang di chuyển, quân bị ăn, hạt sáng. */
    OVER_PIECES,
    /** Lớp phủ: banner kết thúc ván. */
    OVERLAY
}
