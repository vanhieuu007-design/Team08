package animation;

/**
 * Hàm easing: ánh xạ tiến độ tuyến tính t ∈ [0,1] sang tiến độ "tự nhiên".
 * Là functional interface nên có thể truyền lambda hoặc dùng các hằng có sẵn.
 */
@FunctionalInterface
public interface Easing {

    double apply(double t);

    Easing LINEAR = t -> t;

    Easing EASE_OUT_CUBIC = t -> 1 - Math.pow(1 - t, 3);

    Easing EASE_IN_CUBIC = t -> t * t * t;

    Easing EASE_IN_OUT_CUBIC = t -> t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;

    Easing EASE_OUT_QUART = t -> 1 - Math.pow(1 - t, 4);

    /** Vượt quá đích một chút rồi quay lại - tạo cảm giác "nảy". */
    Easing EASE_OUT_BACK = t -> {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    };

    Easing EASE_OUT_BOUNCE = t -> {
        double n1 = 7.5625;
        double d1 = 2.75;
        if (t < 1 / d1) {
            return n1 * t * t;
        } else if (t < 2 / d1) {
            t -= 1.5 / d1;
            return n1 * t * t + 0.75;
        } else if (t < 2.5 / d1) {
            t -= 2.25 / d1;
            return n1 * t * t + 0.9375;
        } else {
            t -= 2.625 / d1;
            return n1 * t * t + 0.984375;
        }
    };

    static double clamp01(double t) {
        return t < 0 ? 0 : (t > 1 ? 1 : t);
    }

    static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }
}
