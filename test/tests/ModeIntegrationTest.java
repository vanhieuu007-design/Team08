package tests;

import logic.ChessAi;
import logic.Game;
import logic.GameStatus;
import model.PieceColor;
import model.PieceType;
import model.Position;
import puzzle.ChessPuzzle;
import puzzle.PuzzleManager;

/** Smoke tests for the playable AI and puzzle modes. */
public final class ModeIntegrationTest {
    public static void main(String[] args) {
        PuzzleManager puzzles = new PuzzleManager();
        puzzles.validateAll();
        for (ChessPuzzle puzzle : puzzles.getPuzzles()) {
            Game game = new Game();
            game.loadFen(puzzle.getFen());
            if (!puzzles.isCorrect(puzzle, puzzle.getSolutionUci())) {
                throw new AssertionError("Puzzle solution rejected: " + puzzle.getId());
            }
            var solution = game.findLegalMove(Position.fromAlgebraic(puzzle.getSolutionUci().substring(0, 2)),
                    Position.fromAlgebraic(puzzle.getSolutionUci().substring(2, 4)),
                    puzzle.getSolutionUci().length() > 4
                            ? PieceType.fromSymbol(puzzle.getSolutionUci().charAt(4)) : null);
            if (!solution.isPresent()) throw new AssertionError("Puzzle move is not legal: " + puzzle.getId());
            game.makeMove(solution.get());
            if (puzzle.getId().equals("MATE-001") && game.getStatus() != GameStatus.CHECKMATE) {
                throw new AssertionError("Mate-in-one puzzle did not produce checkmate");
            }
        }

        Game game = new Game();
        game.makeMove(game.findLegalMove(Position.fromAlgebraic("e2"),
                Position.fromAlgebraic("e4"), null).orElseThrow());
        String aiMove = new ChessAi(PieceColor.BLACK, 2).chooseMove(game.toFen())
                .orElseThrow(() -> new AssertionError("AI did not return a move"));
        Position from = Position.fromAlgebraic(aiMove.substring(0, 2));
        Position to = Position.fromAlgebraic(aiMove.substring(2, 4));
        PieceType promotion = aiMove.length() > 4 ? PieceType.fromSymbol(aiMove.charAt(4)) : null;
        if (!game.findLegalMove(from, to, promotion).isPresent()) {
            throw new AssertionError("AI returned an illegal move: " + aiMove);
        }
        System.out.println("ModeIntegrationTest: " + puzzles.getPuzzles().size()
                + " puzzle solutions valid; AI legal reply " + aiMove + ". PASS");
    }
}
