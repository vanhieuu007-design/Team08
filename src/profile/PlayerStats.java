package profile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Persistent local profile statistics. No account or network is required. */
public final class PlayerStats {
    private final Path file;
    private int games, draws, whiteWins, blackWins, humanWins, aiWins, puzzlesSolved;
    private int rating = 800;

    public PlayerStats() {
        this(defaultProfilePath());
    }

    private static Path defaultProfilePath() {
        Path current = Paths.get(System.getProperty("user.home"), ".chess_team8", "profile.properties");
        Path legacy = Paths.get(System.getProperty("user.home"), ".aurumchess", "profile.properties");
        if (!Files.isRegularFile(current) && Files.isRegularFile(legacy)) {
            try {
                Files.createDirectories(current.getParent());
                Files.copy(legacy, current);
            } catch (IOException ignored) { return legacy; }
        }
        return current;
    }

    public PlayerStats(Path file) {
        this.file = file;
        load();
    }

    public synchronized void recordGame(boolean draw, boolean whiteWon, boolean againstAi) {
        games++;
        if (draw) draws++;
        else if (whiteWon) whiteWins++;
        else blackWins++;
        if (againstAi && !draw) {
            if (whiteWon) humanWins++;
            else aiWins++;
        }
        save();
    }

    public synchronized void recordPuzzleSolved() { puzzlesSolved++; save(); }

    /** Updates the local ranked ladder. A draw gives a small gain; losses cannot drop below 0. */
    public synchronized int recordRankedResult(boolean draw, boolean playerWon, int opponentRating) {
        int delta = draw ? 8 : (playerWon ? 24 + Math.max(0, (opponentRating - rating) / 100)
                : -Math.max(10, 18 - Math.max(0, (opponentRating - rating) / 100)));
        // Keep the score stable and bounded while rewarding upsets slightly.
        if (!draw && playerWon && opponentRating > rating) delta += 6;
        if (!draw && !playerWon && opponentRating < rating) delta -= 4;
        rating = Math.max(0, rating + delta);
        save();
        return delta;
    }

    public synchronized int getRating() { return rating; }
    public synchronized String getRankName() {
        if (rating < 900) return "Đồng";
        if (rating < 1100) return "Bạc";
        if (rating < 1300) return "Vàng";
        if (rating < 1500) return "Bạch Kim";
        if (rating < 1750) return "Kim Cương";
        if (rating < 2000) return "Tinh Anh";
        if (rating < 2300) return "Cao Thủ";
        return "Chiến Tướng";
    }
    public synchronized int getNextRankThreshold() {
        int[] thresholds = {900, 1100, 1300, 1500, 1750, 2000, 2300};
        for (int threshold : thresholds) if (rating < threshold) return threshold;
        return 2500;
    }
    public synchronized int getRankProgress() {
        int[] thresholds = {800, 900, 1100, 1300, 1500, 1750, 2000, 2300};
        int lower = 800, upper = 2500;
        for (int threshold : thresholds) { if (rating >= threshold) lower = threshold; else { upper = threshold; break; } }
        if (rating >= 2300) { lower = 2300; upper = 2500; }
        return Math.max(0, Math.min(100, (rating - lower) * 100 / Math.max(1, upper - lower)));
    }
    public synchronized int getRankedAiDepth() {
        if (rating < 900) return 1;
        if (rating < 1100) return 2;
        if (rating < 1300) return 2;
        if (rating < 1500) return 3;
        if (rating < 1750) return 3;
        if (rating < 2000) return 4;
        if (rating < 2300) return 4;
        return 5;
    }
    public synchronized int getGames() { return games; }
    public synchronized int getDraws() { return draws; }
    public synchronized int getWhiteWins() { return whiteWins; }
    public synchronized int getBlackWins() { return blackWins; }
    public synchronized int getHumanWins() { return humanWins; }
    public synchronized int getAiWins() { return aiWins; }
    public synchronized int getPuzzlesSolved() { return puzzlesSolved; }

    private void load() {
        if (!Files.isRegularFile(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
            games = number(p, "games"); draws = number(p, "draws");
            whiteWins = number(p, "whiteWins"); blackWins = number(p, "blackWins");
            humanWins = number(p, "humanWins"); aiWins = number(p, "aiWins");
            puzzlesSolved = number(p, "puzzlesSolved");
            rating = Math.max(0, number(p, "rating", 800));
        } catch (IOException ignored) { /* Keep a fresh in-memory profile if the file is unreadable. */ }
    }

    private static int number(Properties p, String key) { return number(p, key, 0); }

    private static int number(Properties p, String key, int fallback) {
        try { return Math.max(0, Integer.parseInt(p.getProperty(key, Integer.toString(fallback)))); }
        catch (NumberFormatException ex) { return 0; }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            Properties p = new Properties();
            p.setProperty("games", Integer.toString(games)); p.setProperty("draws", Integer.toString(draws));
            p.setProperty("whiteWins", Integer.toString(whiteWins)); p.setProperty("blackWins", Integer.toString(blackWins));
            p.setProperty("humanWins", Integer.toString(humanWins)); p.setProperty("aiWins", Integer.toString(aiWins));
            p.setProperty("puzzlesSolved", Integer.toString(puzzlesSolved));
            p.setProperty("rating", Integer.toString(rating));
            try (OutputStream out = Files.newOutputStream(file)) { p.store(out, "Chess_Team8 local profile"); }
        } catch (IOException ignored) { /* Gameplay must remain available if persistence is unavailable. */ }
    }
}
