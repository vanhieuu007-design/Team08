package puzzle;

import logic.MoveValidator;
import model.FenParser;
import model.Move;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Owns the curated puzzle set and validates every stored solution against the chess rules. */
public final class PuzzleManager {
    private final List<ChessPuzzle> puzzles = Collections.unmodifiableList(Arrays.asList(
            new ChessPuzzle("TAC-001", "Win the queen with check",
                    "q5k1/8/8/8/8/8/8/R5K1 w - - 0 1", "a1a8",
                    "Look at the open a-file.",
                    "The rook captures the queen on a8 and gives check along the eighth rank.", 600),
            new ChessPuzzle("TAC-002", "Remove the checking queen",
                    "4k3/8/8/8/8/8/4q3/3QK3 w - - 0 1", "d1e2",
                    "Your king is in check. Can your queen capture the attacker?",
                    "Qxe2 captures the checking queen. The queen on e2 is not attacked by the black king.", 700),
            new ChessPuzzle("MATE-001", "Deliver checkmate in one",
                    "7k/6pp/5KQ1/8/8/8/8/8 w - - 0 1", "g6g7",
                    "Look for a queen move that is protected by your king.",
                    "Qg7# is checkmate. The white king protects the queen on g7, while the queen covers the escape squares.", 900)
    ));
    private final MoveValidator validator = new MoveValidator();

    public List<ChessPuzzle> getPuzzles() { return puzzles; }

    public boolean isCorrect(ChessPuzzle puzzle, String uci) {
        if (puzzle == null || uci == null) return false;
        FenParser.FenPosition position = FenParser.parse(puzzle.getFen());
        Optional<Move> legal = validator.allLegalMoves(position.board(), position.sideToMove())
                .stream().filter(move -> move.toUci().equalsIgnoreCase(uci)).findFirst();
        return legal.isPresent() && puzzle.getSolutionUci().equalsIgnoreCase(uci);
    }

    /** Fails fast at startup/tests if curated puzzle data contains an illegal solution. */
    public void validateAll() {
        for (ChessPuzzle puzzle : puzzles) {
            FenParser.FenPosition position = FenParser.parse(puzzle.getFen());
            boolean found = validator.allLegalMoves(position.board(), position.sideToMove()).stream()
                    .anyMatch(move -> move.toUci().equalsIgnoreCase(puzzle.getSolutionUci()));
            if (!found) throw new IllegalStateException("Invalid solution in puzzle " + puzzle.getId());
        }
    }
}
