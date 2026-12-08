package audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Quản lý âm thanh:
 * <ul>
 *     <li>Ưu tiên nạp file .wav từ resources/sounds (classpath hoặc thư mục trên đĩa),</li>
 *     <li>nếu không có thì dùng âm thanh tổng hợp từ {@link SoundSynthesizer},</li>
 *     <li>mỗi hiệu ứng có một "pool" vài Clip để phát chồng nhau không bị cắt,</li>
 *     <li>phát trên luồng nền để không chặn giao diện,</li>
 *     <li>nếu máy không có thiết bị âm thanh, tự tắt mà không làm crash game.</li>
 * </ul>
 */
public class SoundManager {

    private static final int CLIPS_PER_EFFECT = 3;

    private final Map<SoundEffect, List<Clip>> clips = new EnumMap<>(SoundEffect.class);
    private final Map<SoundEffect, Integer> nextIndex = new EnumMap<>(SoundEffect.class);
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sound-player");
        t.setDaemon(true);
        return t;
    });
    private volatile boolean enabled = true;
    private volatile boolean available = true;
    private volatile boolean loaded = false;

    public SoundManager() {
        // Nạp trên luồng nền để không làm chậm lúc mở cửa sổ
        executor.submit(this::loadAll);
    }

    private void loadAll() {
        try {
            for (SoundEffect effect : SoundEffect.values()) {
                List<Clip> pool = new ArrayList<>();
                for (int i = 0; i < CLIPS_PER_EFFECT; i++) {
                    Clip clip = createClip(effect);
                    if (clip != null) {
                        pool.add(clip);
                    }
                }
                synchronized (clips) {
                    clips.put(effect, pool);
                }
            }
            loaded = true;
        } catch (Throwable ex) {
            // Không có thiết bị âm thanh (máy ảo, server...) -> chạy im lặng
            available = false;
            System.err.println("[SoundManager] Âm thanh bị tắt: " + ex.getMessage());
        }
    }

    private Clip createClip(SoundEffect effect) throws Exception {
        Clip clip = AudioSystem.getClip();
        AudioInputStream stream = openResource(effect);
        if (stream != null) {
            clip.open(stream);
            stream.close();
        } else {
            byte[] pcm = SoundSynthesizer.synthesize(effect);
            AudioFormat format = new AudioFormat(SoundSynthesizer.SAMPLE_RATE, 16, 1, true, false);
            clip.open(format, pcm, 0, pcm.length);
        }
        return clip;
    }

    private AudioInputStream openResource(SoundEffect effect) {
        try {
            InputStream in = SoundManager.class.getResourceAsStream("/sounds/" + effect.fileName());
            if (in != null) {
                return AudioSystem.getAudioInputStream(new BufferedInputStream(in));
            }
            File file = new File("resources/sounds/" + effect.fileName());
            if (file.isFile()) {
                return AudioSystem.getAudioInputStream(file);
            }
        } catch (Exception ex) {
            System.err.println("[SoundManager] Không đọc được " + effect.fileName() + ": " + ex.getMessage());
        }
        return null;
    }

    /** Phát hiệu ứng (không chặn luồng gọi). */
    public void play(SoundEffect effect) {
        if (!enabled || !available) {
            return;
        }
        executor.submit(() -> {
            if (!loaded) {
                return;
            }
            List<Clip> pool;
            synchronized (clips) {
                pool = clips.get(effect);
            }
            if (pool == null || pool.isEmpty()) {
                return;
            }
            int index = nextIndex.getOrDefault(effect, 0);
            nextIndex.put(effect, (index + 1) % pool.size());
            Clip clip = pool.get(index);
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        });
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAvailable() {
        return available;
    }

    /** Giải phóng tài nguyên âm thanh khi đóng ứng dụng. */
    public void shutdown() {
        executor.submit(() -> {
            synchronized (clips) {
                clips.values().forEach(list -> list.forEach(Clip::close));
                clips.clear();
            }
        });
        executor.shutdown();
    }
}
