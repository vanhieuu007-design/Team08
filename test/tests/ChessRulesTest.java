package tests;

import logic.Game;
import logic.GameStatus;
import logic.MoveRecord;
import logic.MoveValidator;
import model.Board;
import model.FenParser;
import model.Move;
import model.Piece;
import model.PieceColor;
import model.PieceType;
import model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Bộ test luật cờ vua - KHÔNG cần thư viện ngoài (chạy trực tiếp hàm main).
 * <p>
 * Gồm 2 phần:
 * <ol>
 *   <li>Perft: đếm số nút cây nước đi ở các thế cờ chuẩn và so với giá trị đã biết.
 *       Đây là cách kiểm tra "chuẩn công nghiệp" cho bộ sinh nước đi - chỉ cần sai
 *       một luật nhỏ (nhập thành, en passant, ghim...) là con số sẽ lệch.</li>
 *   <li>Các test tình huống: chiếu hết, hết nước, hòa, phong cấp, undo, SAN...</li>
 * </ol>
 */
public class ChessRulesTest {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        boolean quick = args.length > 0 && args[0].equals("--quick");

        section("PERFT (kiểm tra bộ sinh nước đi)");
        perftTest("Start position", FenParser.START_FEN, quick ? new long[]{20, 400, 8902} : new long[]{20, 400, 8902, 197281});
        perftTest("Kiwipete", "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1",
                quick ? new long[]{48, 2039} : new long[]{48, 2039, 97862});
        perftTest("Position 3 (en passant / pins)", "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1",
                quick ? new long[]{14, 191, 2812} : new long[]{14, 191, 2812, 43238});
        perftTest("Position 4 (promotion / castling)", "r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1",
                quick ? new long[]{6, 264} : new long[]{6, 264, 9467});
        perftTest("Position 5", "rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8",
                quick ? new long[]{44, 1486} : new long[]{44, 1486, 62379});

        section("Luật di chuyển cơ bản");
        testInitialMoves();
        testPinnedPieceCannotMove();
        testKingCannotMoveIntoCheck();
        testMustResolveCheck();

        section("Nhập thành");
        testCastlingBothSides();
        testNoCastlingThroughCheck();
        testNoCastlingWhileInCheck();
        testNoCastlingAfterRookMoved();
        testCastlingAllowedWhenRookAttacked();

        section("Bắt tốt qua đường");
        testEnPassant();
        testEnPassantOnlyImmediately();
        testEnPassantExposingKingIsIllegal();

        section("Phong cấp");
        testPromotionAllPieces();
        testPromotionWithCapture();

        section("Chiếu / Chiếu hết / Hòa");
        testFoolsMate();
        testScholarsMate();
        testStalemate();
        testInsufficientMaterial();
        testThreefoldRepetition();
        testFiftyMoveRule();

        section("Undo / Restart");
        testUndoRestoresEverything();
        testUndoAfterCheckmate();
        testUndoCastlingAndEnPassant();
        testResetAfterMoves();

        section("Ký hiệu SAN");
        testSanDisambiguation();
        testSanSpecialMoves();

        long elapsed = System.currentTimeMillis() - start;
        System.out.println();
        System.out.println("==================================================");
        System.out.printf("KẾT QUẢ: %d passed, %d failed  (%d ms)%n", passed, failed, elapsed);
        failures.forEach(f -> System.out.println("  ✗ " + f));
        System.out.println("==================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // =============================================================== PERFT

    private static long perft(Board board, PieceColor side, int depth, MoveValidator v) {
        if (depth == 0) {
            return 1;
        }
        List<Move> moves = v.allLegalMoves(board, side);
        if (depth == 1) {
            return moves.size();
        }
        long nodes = 0;
        for (Move m : moves) {
            board.makeMove(m);
            nodes += perft(board, side.opposite(), depth - 1, v);
            board.undoMove(m);
        }
        return nodes;
    }

    private static void perftTest(String name, String fen, long[] expected) {
        MoveValidator v = new MoveValidator();
        for (int depth = 1; depth <= expected.length; depth++) {
            FenParser.FenPosition pos = FenParser.parse(fen);
            String before = pos.board().toPlacementFen();
            long nodes = perft(pos.board(), pos.sideToMove(), depth, v);
            check(name + " depth " + depth + " = " + expected[depth - 1] + " (got " + nodes + ")",
                    nodes == expected[depth - 1]);
            check(name + " depth " + depth + ": make/undo trả bàn cờ về nguyên trạng",
                    before.equals(pos.board().toPlacementFen()));
        }
    }

    // =============================================================== cơ bản

    private static void testInitialMoves() {
        Game g = new Game();
        check("Thế ban đầu có 20 nước", g.getAllLegalMoves().size() == 20);
        check("Mã b1 có 2 nước", g.getLegalMoves(sq("b1")).size() == 2);
        check("Tốt e2 có 2 nước", g.getLegalMoves(sq("e2")).size() == 2);
        check("Xe a1 bị chặn, 0 nước", g.getLegalMoves(sq("a1")).isEmpty());
        check("Không thể đi quân Đen khi tới lượt Trắng", g.getLegalMoves(sq("e7")).isEmpty());
        check("Trạng thái ban đầu ONGOING", g.getStatus() == GameStatus.ONGOING);
    }

    private static void testPinnedPieceCannotMove() {
        // Mã e2 bị Xe e8 ghim vào Vua e1
        Game g = gameFromFen("4r2k/8/8/8/8/8/4N3/4K3 w - - 0 1");
        check("Quân bị ghim không được đi", g.getLegalMoves(sq("e2")).isEmpty());
    }

    private static void testKingCannotMoveIntoCheck() {
        Game g = gameFromFen("7k/8/8/8/8/8/3r4/4K3 w - - 0 1");
        boolean intoD2Attack = g.findLegalMove(sq("e1"), sq("e2"), null).isPresent();
        boolean capture = g.findLegalMove(sq("e1"), sq("d2"), null).isPresent();
        check("Vua không đi vào ô bị tấn công (e2)", !intoD2Attack);
        check("Vua được ăn Xe không được bảo vệ (d2)", capture);
    }

    private static void testMustResolveCheck() {
        // Trắng bị Hậu Đen e4 chiếu, chỉ những nước giải chiếu mới hợp lệ
        Game g = gameFromFen("4k3/8/8/8/4q3/8/3P1P2/R3K3 w Q - 0 1");
        check("Đang bị chiếu", g.getStatus() == GameStatus.CHECK);
        for (Move m : g.getAllLegalMoves()) {
            check("Nước " + m + " không được là nhập thành khi bị chiếu", !m.isCastling());
        }
        check("Xe a1 không thể đi nước không giải chiếu (a1-a5)",
                g.findLegalMove(sq("a1"), sq("a5"), null).isEmpty());
    }

    // =============================================================== nhập thành

    private static void testCastlingBothSides() {
        Game g = gameFromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        check("Trắng có thể nhập thành gần", g.findLegalMove(sq("e1"), sq("g1"), null).isPresent());
        check("Trắng có thể nhập thành xa", g.findLegalMove(sq("e1"), sq("c1"), null).isPresent());
        MoveRecord r = g.makeMove(g.findLegalMove(sq("e1"), sq("g1"), null).get());
        check("Sau O-O: Vua ở g1", type(g, "g1") == PieceType.KING);
        check("Sau O-O: Xe ở f1", type(g, "f1") == PieceType.ROOK);
        check("Sau O-O: h1 trống", g.getBoard().getPiece(sq("h1")) == null);
        check("SAN là O-O", r.getSan().equals("O-O"));
        MoveRecord r2 = g.makeMove(g.findLegalMove(sq("e8"), sq("c8"), null).get());
        check("Đen O-O-O: Xe ở d8", type(g, "d8") == PieceType.ROOK);
        check("SAN là O-O-O", r2.getSan().equals("O-O-O"));
    }

    private static void testNoCastlingThroughCheck() {
        // Xe Đen f8 khống chế f1 -> không thể nhập thành gần; d8 khống chế d1 -> không nhập thành xa
        Game g = gameFromFen("3rkr2/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        check("Không nhập thành đi qua ô bị tấn công (f1)", g.findLegalMove(sq("e1"), sq("g1"), null).isEmpty());
        check("Không nhập thành đi qua ô bị tấn công (d1)", g.findLegalMove(sq("e1"), sq("c1"), null).isEmpty());
        // Ô đích bị tấn công
        Game g2 = gameFromFen("4k1r1/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        check("Không nhập thành vào ô bị tấn công (g1)", g2.findLegalMove(sq("e1"), sq("g1"), null).isEmpty());
        check("Vẫn nhập thành xa được", g2.findLegalMove(sq("e1"), sq("c1"), null).isPresent());
    }

    private static void testNoCastlingWhileInCheck() {
        Game g = gameFromFen("4k3/8/8/8/8/8/8/R3K2r w Q - 0 1");
        check("Không nhập thành khi đang bị chiếu", g.findLegalMove(sq("e1"), sq("c1"), null).isEmpty());
    }

    private static void testNoCastlingAfterRookMoved() {
        Game g = gameFromFen("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        play(g, "h1h2", "e8d8", "h2h1", "d8e8");
        check("Xe h1 đã di chuyển -> mất quyền nhập thành gần", g.findLegalMove(sq("e1"), sq("g1"), null).isEmpty());
        check("Vẫn còn quyền nhập thành xa", g.findLegalMove(sq("e1"), sq("c1"), null).isPresent());
        g.undo();
        g.undo();
        g.undo();
        g.undo();
        check("Undo về đầu -> có lại quyền nhập thành gần", g.findLegalMove(sq("e1"), sq("g1"), null).isPresent());
    }

    private static void testCastlingAllowedWhenRookAttacked() {
        // Xe a1 và ô b1 bị tấn công vẫn nhập thành xa được (chỉ ô Vua đi qua mới quan trọng)
        Game g = gameFromFen("1r2k3/8/8/8/8/8/8/R3K3 w Q - 0 1");
        check("Ô b1 bị tấn công vẫn nhập thành xa được", g.findLegalMove(sq("e1"), sq("c1"), null).isPresent());
    }

    // =============================================================== en passant

    private static void testEnPassant() {
        Game g = new Game();
        play(g, "e2e4", "a7a6", "e4e5", "d7d5");
        Move ep = g.findLegalMove(sq("e5"), sq("d6"), null).orElse(null);
        check("Có nước bắt tốt qua đường e5xd6", ep != null && ep.isEnPassant());
        MoveRecord r = g.makeMove(ep);
        check("Tốt d5 đã bị bắt", g.getBoard().getPiece(sq("d5")) == null);
        check("Tốt trắng ở d6", type(g, "d6") == PieceType.PAWN);
        check("SAN là exd6", r.getSan().equals("exd6"));
    }

    private static void testEnPassantOnlyImmediately() {
        Game g = new Game();
        play(g, "e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "h7h6");
        check("Bắt tốt qua đường chỉ hợp lệ ngay nước kế tiếp", g.findLegalMove(sq("e5"), sq("d6"), null).isEmpty());
    }

    private static void testEnPassantExposingKingIsIllegal() {
        // Vua trắng a5, tốt b5, tốt đen c7->c5: bxc6 sẽ làm lộ Vua trước Xe h5
        Game g = gameFromFen("8/2p5/8/KP5r/8/8/8/7k b - - 0 1");
        play(g, "c7c5");
        check("Bắt tốt qua đường làm lộ Vua là không hợp lệ", g.findLegalMove(sq("b5"), sq("c6"), null).isEmpty());
    }

    // =============================================================== phong cấp

    private static void testPromotionAllPieces() {
        for (PieceType t : PieceType.promotionChoices()) {
            Game g = gameFromFen("7k/P7/8/8/8/8/8/K7 w - - 0 1");
            Move m = g.findLegalMove(sq("a7"), sq("a8"), t).orElse(null);
            check("Có nước phong cấp thành " + t, m != null);
            MoveRecord r = g.makeMove(m);
            check("a8 là " + t, type(g, "a8") == t);
            check("SAN phong cấp: " + r.getSan(), r.getSan().startsWith("a8=" + t.symbol()));
            g.undo();
            check("Undo phong cấp trả lại Tốt ở a7", type(g, "a7") == PieceType.PAWN && g.getBoard().getPiece(sq("a8")) == null);
        }
    }

    private static void testPromotionWithCapture() {
        Game g = gameFromFen("1r5k/P7/8/8/8/8/8/K7 w - - 0 1");
        MoveRecord r = g.makeMove(g.findLegalMove(sq("a7"), sq("b8"), PieceType.QUEEN).get());
        check("Ăn quân + phong cấp: SAN axb8=Q+", r.getSan().equals("axb8=Q+"));
        g.undo();
        check("Undo trả lại Xe đen ở b8", type(g, "b8") == PieceType.ROOK);
    }

    // =============================================================== chiếu / hòa

    private static void testFoolsMate() {
        Game g = new Game();
        play(g, "f2f3", "e7e5", "g2g4", "d8h4");
        check("Fool's mate: CHECKMATE", g.getStatus() == GameStatus.CHECKMATE);
        check("Đen thắng", g.getWinner().orElse(null) == PieceColor.BLACK);
        check("SAN có dấu #", g.getLastMove().get().getSan().equals("Qh4#"));
        check("Không còn nước hợp lệ", g.getAllLegalMoves().isEmpty());
    }

    private static void testScholarsMate() {
        Game g = new Game();
        play(g, "e2e4", "e7e5", "f1c4", "b8c6", "d1h5", "g8f6", "h5f7");
        check("Scholar's mate: CHECKMATE", g.getStatus() == GameStatus.CHECKMATE);
        check("SAN Qxf7#", g.getLastMove().get().getSan().equals("Qxf7#"));
    }

    private static void testStalemate() {
        Game s = gameFromFen("7k/8/6Q1/8/8/8/8/K7 b - - 0 1");
        check("Stalemate được phát hiện", s.getStatus() == GameStatus.STALEMATE);
        check("Stalemate là hòa", s.getStatus().isDraw());
        Game s2 = gameFromFen("k7/8/8/8/8/8/5Q2/K7 w - - 0 1");
        play(s2, "f2b6");
        check("Nước Qb6 gây stalemate", s2.getStatus() == GameStatus.STALEMATE);
    }

    private static void testInsufficientMaterial() {
        check("K vs K", gameFromFen("8/8/8/4k3/8/8/8/4K3 w - - 0 1").getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
        check("K+B vs K", gameFromFen("8/8/8/4k3/8/8/8/2B1K3 w - - 0 1").getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
        check("K+N vs K", gameFromFen("8/8/8/4k3/8/8/8/1N2K3 w - - 0 1").getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
        check("K+B vs K+B cùng màu ô", gameFromFen("2b5/8/8/4k3/8/8/8/4KB2 w - - 0 1").getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
        check("K+B vs K+B khác màu ô KHÔNG hòa", gameFromFen("1b6/8/8/4k3/8/8/8/4KB2 w - - 0 1").getStatus() == GameStatus.ONGOING);
        check("K+R vs K KHÔNG hòa", gameFromFen("8/8/8/4k3/8/8/8/R3K3 w - - 0 1").getStatus() == GameStatus.ONGOING);
        check("K+N+N vs K KHÔNG tự động hòa", gameFromFen("8/8/8/4k3/8/8/8/1NN1K3 w - - 0 1").getStatus() == GameStatus.ONGOING);
        // Ăn quân cuối cùng dẫn tới hòa
        Game g = gameFromFen("8/8/8/4k3/8/8/4r3/4K3 w - - 0 1");
        play(g, "e1e2");
        check("Vua ăn Xe cuối cùng -> hòa", g.getStatus() == GameStatus.DRAW_INSUFFICIENT_MATERIAL);
    }

    private static void testThreefoldRepetition() {
        Game g = new Game();
        play(g, "g1f3", "g8f6", "f3g1", "f6g8"); // thế ban đầu lần 2
        check("Lặp 2 lần chưa hòa", g.getStatus() == GameStatus.ONGOING);
        play(g, "g1f3", "g8f6", "f3g1", "f6g8"); // lần 3
        check("Lặp 3 lần -> hòa", g.getStatus() == GameStatus.DRAW_THREEFOLD_REPETITION);
        g.undo();
        check("Undo -> hết hòa", g.getStatus() == GameStatus.ONGOING);
    }

    private static void testFiftyMoveRule() {
        Game g = gameFromFen("8/8/8/4k3/8/8/8/R3K3 w - - 99 80");
        play(g, "a1a2");
        check("Nửa nước thứ 100 -> hòa 50 nước", g.getStatus() == GameStatus.DRAW_FIFTY_MOVE);
        Game g2 = gameFromFen("8/8/8/4k3/8/8/P7/R3K3 w - - 99 80");
        play(g2, "a2a3");
        check("Đi tốt reset đồng hồ 50 nước", g2.getHalfmoveClock() == 0 && g2.getStatus() == GameStatus.ONGOING);
    }

    // =============================================================== undo

    private static void testUndoRestoresEverything() {
        Game g = new Game();
        String fen0 = g.toFen();
        play(g, "e2e4", "d7d5", "e4d5", "d8d5", "b1c3", "d5a5", "d2d4", "c7c6", "g1f3", "c8g4");
        while (g.canUndo()) {
            g.undo();
        }
        check("Undo toàn bộ trả về FEN ban đầu", g.toFen().equals(fen0));
        check("20 nước hợp lệ sau khi undo hết", g.getAllLegalMoves().size() == 20);
        check("Lượt về Trắng", g.getTurn() == PieceColor.WHITE);
    }

    private static void testUndoAfterCheckmate() {
        Game g = new Game();
        play(g, "f2f3", "e7e5", "g2g4", "d8h4");
        g.undo();
        check("Undo sau chiếu hết -> ván tiếp tục", g.getStatus() == GameStatus.ONGOING && g.getTurn() == PieceColor.BLACK);
        check("Đen lại có nước đi", !g.getAllLegalMoves().isEmpty());
    }

    private static void testUndoCastlingAndEnPassant() {
        Game g = gameFromFen("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        String fen0 = g.toFen();
        play(g, "e1c1");
        g.undo();
        check("Undo nhập thành", g.toFen().equals(fen0));
        Game e = new Game();
        play(e, "e2e4", "a7a6", "e4e5", "d7d5");
        String before = e.toFen();
        play(e, "e5d6");
        e.undo();
        check("Undo bắt tốt qua đường", e.toFen().equals(before));
        check("Sau undo vẫn bắt tốt qua đường được", e.findLegalMove(sq("e5"), sq("d6"), null).isPresent());
    }

    private static void testResetAfterMoves() {
        Game g = new Game();
        play(g, "e2e4", "e7e5");
        g.reset();
        check("Reset xóa lịch sử", g.getHistory().isEmpty());
        check("Reset về thế ban đầu", g.toFen().equals(FenParser.START_FEN));
    }

    // =============================================================== SAN

    private static void testSanDisambiguation() {
        Game g = gameFromFen("8/8/8/3k4/8/8/4K3/R6R w - - 0 1");
        MoveRecord r = g.makeMove(g.findLegalMove(sq("a1"), sq("c1"), null).get());
        check("Rac1 (khử nhập nhằng theo cột): " + r.getSan(), r.getSan().equals("Rac1"));
        Game g2 = gameFromFen("7k/8/8/R7/8/8/8/R3K3 w - - 0 1");
        MoveRecord r2 = g2.makeMove(g2.findLegalMove(sq("a1"), sq("a3"), null).get());
        check("R1a3 (khử nhập nhằng theo hàng): " + r2.getSan(), r2.getSan().equals("R1a3"));
        Game g3 = gameFromFen("7k/8/8/8/8/1N3N2/8/4K3 w - - 0 1");
        MoveRecord r3 = g3.makeMove(g3.findLegalMove(sq("b3"), sq("d4"), null).get());
        check("Nbd4: " + r3.getSan(), r3.getSan().equals("Nbd4"));
    }

    private static void testSanSpecialMoves() {
        Game g = new Game();
        MoveRecord r = g.makeMove(g.findLegalMove(sq("g1"), sq("f3"), null).get());
        check("Nf3", r.getSan().equals("Nf3"));
        play(g, "d7d5", "e2e4");
        MoveRecord cap = g.makeMove(g.findLegalMove(sq("d5"), sq("e4"), null).get());
        check("dxe4", cap.getSan().equals("dxe4"));
    }

    // =============================================================== helpers

    private static Game gameFromFen(String fen) {
        Game g = new Game();
        g.loadFen(fen);
        return g;
    }

    private static void play(Game g, String... uciMoves) {
        for (String uci : uciMoves) {
            Position from = sq(uci.substring(0, 2));
            Position to = sq(uci.substring(2, 4));
            PieceType promo = uci.length() > 4 ? PieceType.fromSymbol(uci.charAt(4)) : null;
            Move m = g.findLegalMove(from, to, promo)
                    .orElseThrow(() -> new IllegalStateException("Nước không hợp lệ trong test: " + uci));
            g.makeMove(m);
        }
    }

    private static Position sq(String s) {
        return Position.fromAlgebraic(s);
    }

    private static PieceType type(Game g, String square) {
        Piece p = g.getBoard().getPiece(sq(square));
        return p == null ? null : p.getType();
    }

    private static void section(String name) {
        System.out.println();
        System.out.println("── " + name + " ──");
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("  ✓ " + name);
        } else {
            failed++;
            failures.add(name);
            System.out.println("  ✗ " + name);
        }
    }
}
