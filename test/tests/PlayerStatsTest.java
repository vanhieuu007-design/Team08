package tests;

import profile.PlayerStats;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PlayerStatsTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("aurum-profile-test");
        Path file = dir.resolve("profile.properties");
        PlayerStats first = new PlayerStats(file);
        first.recordGame(false, true, true);
        first.recordGame(true, false, false);
        first.recordPuzzleSolved();
        first.recordRankedResult(false, true, 1200);
        PlayerStats reloaded = new PlayerStats(file);
        if (reloaded.getGames() != 2 || reloaded.getHumanWins() != 1
                || reloaded.getDraws() != 1 || reloaded.getPuzzlesSolved() != 1 || reloaded.getRating() <= 800) {
            throw new AssertionError("Profile persistence failed");
        }
        PlayerStats ladder = new PlayerStats(dir.resolve("ladder.properties"));
        for (int i = 0; i < 5; i++) ladder.recordRankedResult(false, true, ladder.getRating() + 100);
        if (!"Bạc".equals(ladder.getRankName()) || ladder.getRankedAiDepth() < 2
                || ladder.getRankProgress() < 0 || ladder.getRankProgress() > 100) {
            throw new AssertionError("Rank ladder progression failed: " + ladder.getRating() + " / " + ladder.getRankName());
        }
        Files.deleteIfExists(file);
        Files.deleteIfExists(dir.resolve("ladder.properties"));
        Files.deleteIfExists(dir);
        System.out.println("PlayerStatsTest: persistence PASS");
    }
}
