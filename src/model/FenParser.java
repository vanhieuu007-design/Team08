package model;

/**
 * Đọc chuỗi FEN (Forsyth–Edwards Notation) thành thế cờ.
 * Dùng cho test (perft, các tình huống luật đặc biệt) và để nạp thế cờ tùy ý.
 */
public final class FenParser {

    public static final String START_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    /** Kết quả phân tích FEN. */
    public static final class FenPosition {
        private final Board board;
        private final PieceColor sideToMove;
        private final int halfmoveClock;
        private final int fullmoveNumber;

        FenPosition(Board board, PieceColor sideToMove, int halfmoveClock, int fullmoveNumber) {
            this.board = board;
            this.sideToMove = sideToMove;
            this.halfmoveClock = halfmoveClock;
            this.fullmoveNumber = fullmoveNumber;
        }

        public Board board() {
            return board;
        }

        public PieceColor sideToMove() {
            return sideToMove;
        }

        public int halfmoveClock() {
            return halfmoveClock;
        }

        public int fullmoveNumber() {
            return fullmoveNumber;
        }
    }

    private FenParser() {
    }

    public static FenPosition parse(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN rỗng");
        }
        String[] parts = fen.trim().split("\\s+");
        Board board = new Board();

        // 1. Xếp quân
        String[] ranks = parts[0].split("/");
        if (ranks.length != 8) {
            throw new IllegalArgumentException("FEN phải có 8 hàng: " + fen);
        }
        for (int i = 0; i < 8; i++) {
            int rank = 7 - i;
            int file = 0;
            for (char c : ranks[i].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += c - '0';
                } else {
                    if (file > 7) {
                        throw new IllegalArgumentException("Hàng FEN quá dài: " + ranks[i]);
                    }
                    Piece piece = PieceFactory.fromFen(c);
                    board.setPiece(Position.of(file, rank), piece);
                    file++;
                }
            }
            if (file != 8) {
                throw new IllegalArgumentException("Hàng FEN không đủ 8 ô: " + ranks[i]);
            }
        }

        // 2. Lượt đi
        PieceColor side = parts.length > 1 && parts[1].equals("b") ? PieceColor.BLACK : PieceColor.WHITE;

        // 3. Quyền nhập thành: quân nào không còn quyền thì được đánh dấu "đã di chuyển"
        String castling = parts.length > 2 ? parts[2] : "-";
        applyCastlingRights(board, PieceColor.WHITE, castling.indexOf('K') >= 0, castling.indexOf('Q') >= 0);
        applyCastlingRights(board, PieceColor.BLACK, castling.indexOf('k') >= 0, castling.indexOf('q') >= 0);

        // 4. Ô bắt tốt qua đường
        if (parts.length > 3 && !parts[3].equals("-")) {
            board.setEnPassantTarget(Position.fromAlgebraic(parts[3]));
        }

        int halfmove = parts.length > 4 ? Integer.parseInt(parts[4]) : 0;
        int fullmove = parts.length > 5 ? Integer.parseInt(parts[5]) : 1;

        markNonHomePiecesMoved(board);
        return new FenPosition(board, side, halfmove, fullmove);
    }

    private static void applyCastlingRights(Board board, PieceColor color, boolean kingside, boolean queenside) {
        int rank = color.homeRank();
        Position kingSq = Position.of(4, rank);
        if (!kingside) {
            markIf(board, Position.of(7, rank), PieceType.ROOK, color);
        }
        if (!queenside) {
            markIf(board, Position.of(0, rank), PieceType.ROOK, color);
        }
        if (!kingside && !queenside) {
            markIf(board, kingSq, PieceType.KING, color);
        }
    }

    private static void markIf(Board board, Position pos, PieceType type, PieceColor color) {
        Piece p = board.getPiece(pos);
        if (p != null && p.getType() == type && p.getColor() == color) {
            board.markMoved(pos, 1);
        }
    }

    /** Vua / Xe không đứng ở ô xuất phát chắc chắn đã di chuyển. */
    private static void markNonHomePiecesMoved(Board board) {
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Position pos = Position.of(f, r);
                Piece p = board.getPiece(pos);
                if (p == null) {
                    continue;
                }
                int home = p.getColor().homeRank();
                if (p.getType() == PieceType.KING && !(r == home && f == 4)) {
                    board.markMoved(pos, 1);
                } else if (p.getType() == PieceType.ROOK && !(r == home && (f == 0 || f == 7))) {
                    board.markMoved(pos, 1);
                }
            }
        }
    }
}
