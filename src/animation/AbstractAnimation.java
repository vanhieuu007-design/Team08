package animation;

/**
 * Cài đặt chung cho animation có thời lượng cố định: độ trễ, thời lượng, easing
 * và tiến độ. Lớp con chỉ cần cài đặt phần vẽ (Template Method).
 */
public abstract class AbstractAnimation implements Animation {

    private final long delayMillis;
    private final long durationMillis;
    private final Easing easing;
    private long startTime = -1;
    private long now;

    protected AbstractAnimation(long delayMillis, long durationMillis, Easing easing) {
        this.delayMillis = Math.max(0, delayMillis);
        this.durationMillis = Math.max(1, durationMillis);
        this.easing = easing;
    }

    @Override
    public void start(long nowMillis) {
        startTime = nowMillis;
        now = nowMillis;
    }

    @Override
    public void update(long nowMillis) {
        now = nowMillis;
    }

    /** Đã qua thời gian trễ chưa. */
    protected boolean hasBegun() {
        return startTime >= 0 && now - startTime >= delayMillis;
    }

    /** Tiến độ tuyến tính 0..1 (0 khi còn trong thời gian trễ). */
    protected double rawProgress() {
        if (startTime < 0) {
            return 0;
        }
        return Easing.clamp01((now - startTime - delayMillis) / (double) durationMillis);
    }

    /** Tiến độ sau easing. */
    protected double progress() {
        return easing.apply(rawProgress());
    }

    /** Thời gian (ms) đã trôi qua kể từ khi hết trễ. */
    protected long elapsedSinceBegin() {
        return Math.max(0, now - startTime - delayMillis);
    }

    protected long now() {
        return now;
    }

    @Override
    public boolean isFinished() {
        return startTime >= 0 && rawProgress() >= 1.0;
    }

    /** Ép animation kết thúc ngay. */
    public void finishNow() {
        startTime = now - delayMillis - durationMillis;
    }
}
