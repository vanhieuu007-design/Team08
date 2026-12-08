package puzzle;

import java.util.Objects;

/** Immutable tactical exercise: a FEN position and the player's expected first move. */
public final class ChessPuzzle {
    private final String id, title, fen, solutionUci, hint, explanation;
    private final int rating;

    public ChessPuzzle(String id, String title, String fen, String solutionUci,
                       String hint, String explanation, int rating) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.fen = Objects.requireNonNull(fen);
        this.solutionUci = Objects.requireNonNull(solutionUci);
        this.hint = Objects.requireNonNull(hint);
        this.explanation = Objects.requireNonNull(explanation);
        this.rating = rating;
    }
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getFen() { return fen; }
    public String getSolutionUci() { return solutionUci; }
    public String getHint() { return hint; }
    public String getExplanation() { return explanation; }
    public int getRating() { return rating; }
}
