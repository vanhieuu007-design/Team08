package audio;

import java.util.Random;

/**
 * Tổng hợp âm thanh bằng toán học (PCM 16-bit mono 44.1kHz) - không cần file .wav.
 * Mỗi hiệu ứng là tổ hợp các sóng sin tắt dần và nhiễu, mô phỏng tiếng quân gỗ đặt
 * xuống bàn, tiếng chuông cảnh báo, hợp âm kết thúc...
 */
public final class SoundSynthesizer {

    public static final float SAMPLE_RATE = 44_100f;

    private SoundSynthesizer() {
    }

    public static byte[] synthesize(SoundEffect effect) {
        switch (effect) {
            case MOVE:
                return toPcm(woodKnock(0.11, 190, 1.0, 7));
            case CAPTURE:
                return toPcm(mix(woodKnock(0.16, 150, 1.0, 11),
                        delay(woodKnock(0.12, 260, 0.75, 13), 0.035)));
            case CASTLE:
                return toPcm(mix(woodKnock(0.11, 190, 0.9, 17), delay(woodKnock(0.11, 170, 0.9, 19), 0.11)));
            case CHECK:
                return toPcm(mix(woodKnock(0.12, 170, 0.8, 23),
                        bell(0.45, 880, 0.35), delay(bell(0.40, 1318.5, 0.28), 0.09)));
            case PROMOTE:
                return toPcm(mix(bell(0.35, 659.3, 0.30), delay(bell(0.35, 830.6, 0.30), 0.08),
                        delay(bell(0.5, 987.8, 0.30), 0.16), delay(bell(0.6, 1318.5, 0.25), 0.24)));
            case GAME_END:
                return toPcm(mix(bell(1.3, 523.3, 0.28), delay(bell(1.2, 659.3, 0.25), 0.12),
                        delay(bell(1.1, 784.0, 0.25), 0.24), delay(bell(1.2, 1046.5, 0.22), 0.36)));
            case SELECT:
                return toPcm(woodKnock(0.05, 420, 0.35, 29));
            case ILLEGAL:
                return toPcm(buzz(0.16, 110, 0.35));
            case GAME_START:
                return toPcm(mix(bell(0.5, 587.3, 0.22), delay(bell(0.7, 880, 0.22), 0.1)));
            default:
                return toPcm(new double[1]);
        }
    }

    // ------------------------------------------------------------------ khối tạo âm

    /** Tiếng gõ gỗ: nhiễu lọc thông thấp + sóng sin tần số thấp, tắt rất nhanh. */
    private static double[] woodKnock(double seconds, double freq, double gain, long seed) {
        int n = (int) (seconds * SAMPLE_RATE);
        double[] out = new double[n];
        Random rnd = new Random(seed);
        double lp = 0;
        for (int i = 0; i < n; i++) {
            double t = i / SAMPLE_RATE;
            double env = Math.exp(-t * 45);
            lp += (rnd.nextGaussian() - lp) * 0.25;                 // lọc thông thấp đơn giản
            double body = Math.sin(2 * Math.PI * freq * t) * Math.exp(-t * 30);
            double click = i < 60 ? (1 - i / 60.0) * 0.6 : 0;      // xung tấn công ban đầu
            out[i] = gain * (0.55 * lp * env + 0.75 * body + click);
        }
        return out;
    }

    /** Tiếng chuông: sin + họa âm, tắt dần. */
    private static double[] bell(double seconds, double freq, double gain) {
        int n = (int) (seconds * SAMPLE_RATE);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / SAMPLE_RATE;
            double attack = Math.min(1, t / 0.004);
            double env = attack * Math.exp(-t * 4.5 / seconds);
            double v = Math.sin(2 * Math.PI * freq * t)
                    + 0.35 * Math.sin(2 * Math.PI * freq * 2.01 * t) * Math.exp(-t * 6)
                    + 0.15 * Math.sin(2 * Math.PI * freq * 3.02 * t) * Math.exp(-t * 10);
            out[i] = gain * env * v;
        }
        return out;
    }

    private static double[] buzz(double seconds, double freq, double gain) {
        int n = (int) (seconds * SAMPLE_RATE);
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            double t = i / SAMPLE_RATE;
            double env = Math.min(1, t / 0.01) * Math.exp(-t * 12);
            out[i] = gain * env * Math.signum(Math.sin(2 * Math.PI * freq * t)) * 0.6;
        }
        return out;
    }

    private static double[] delay(double[] signal, double seconds) {
        int offset = (int) (seconds * SAMPLE_RATE);
        double[] out = new double[signal.length + offset];
        System.arraycopy(signal, 0, out, offset, signal.length);
        return out;
    }

    private static double[] mix(double[]... signals) {
        int len = 0;
        for (double[] s : signals) {
            len = Math.max(len, s.length);
        }
        double[] out = new double[len];
        for (double[] s : signals) {
            for (int i = 0; i < s.length; i++) {
                out[i] += s[i];
            }
        }
        return out;
    }

    /** Chuẩn hóa và chuyển sang PCM 16-bit little-endian, có fade-out chống tiếng "bụp". */
    private static byte[] toPcm(double[] signal) {
        double peak = 1e-9;
        for (double v : signal) {
            peak = Math.max(peak, Math.abs(v));
        }
        double norm = peak > 0.9 ? 0.9 / peak : 1.0;
        int fade = Math.min(400, signal.length);
        byte[] pcm = new byte[signal.length * 2];
        for (int i = 0; i < signal.length; i++) {
            double v = signal[i] * norm;
            if (i >= signal.length - fade) {
                v *= (signal.length - i) / (double) fade;
            }
            short s = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, v * 32767));
            pcm[2 * i] = (byte) (s & 0xFF);
            pcm[2 * i + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return pcm;
    }
}
