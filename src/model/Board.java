package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Bàn cờ 8x8: lưu vị trí quân, ô bắt tốt qua đường, và biết cách
 * thực hiện ({@link #makeMove(Move)}) / hoàn tác ({@link #undoMove(Move)}) một nước đi.
 * <p>
 * Board KHÔNG kiểm tra tính hợp lệ của nước đi - việc đó thuộc về MoveValidator
 * (Single Responsibility). Board chỉ đảm bảo make/undo đối xứng tuyệt đối,
 * nhờ vậy validator có thể "thử" nước đi rồi hoàn tác mà không cần sao chép bàn cờ.
 */
public class Board implements ReadableBoard {

    private static final PieceType[] BACK_RANK = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    /** squares[file][rank] */
    private final Piece[][] squares = new Piece[8][8];
    private Position enPassantTarget;
    /** Ngăn xếp lưu enPassantTarget trước mỗi nước đi để undo (cho phép phần tử null). */
    private final List<Position> enPassantHistory = new ArrayList<>();

    /** Bàn cờ trống. */
    public Board() {
    }

    /** Bàn cờ ở thế khai cuộc chuẩn. */
    public static Board createStandard() {
        Board board = new Board();
        for (int file = 0; file < 8; file++) {
            board.setPiece(Position.of(file, 0), PieceFactory.create(BACK_RANK[file], PieceColor.WHITE));
            board.setPiece(Position.of(file, 1), PieceFactory.create(PieceType.PAWN, PieceColor.WHITE));
            board.setPiece(Position.of(file, 6), PieceFactory.create(PieceType.PAWN, PieceColor.BLACK));
            board.setPiece(Position.of(file, 7), PieceFactory.create(BACK_RANK[file], PieceColor.BLACK));
        }
        return board;
    }

    // ------------------------------------------------------------ truy vấn

    @Override
    public Piece getPiece(Position position) {
        return squares[position.file()][position.rank()];
    }

    @Override
    public Position findKing(PieceColor color) {
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Piece p = squares[f][r];
                if (p != null && p.getType() == PieceType.KING && p.getColor() == color) {
                    return Position.of(f, r);
                }
            }
        }
        return null;
    }

    /** Danh sách các ô có quân của một phe. */
    public List<Position> getOccupiedSquares(PieceColor color) {
        List<Position> result = new ArrayList<>(16);
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Piece p = squares[f][r];
                if (p != null && p.getColor() == color) {
                    result.add(Position.of(f, r));
                }
            }
        }
        return result;
    }

    @Override
    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public void setEnPassantTarget(Position target) {
        this.enPassantTarget = target;
    }

    @Override
    public boolean hasCastlingRight(PieceColor color, boolean kingside) {
        int rank = color.homeRank();
        Piece king = squares[4][rank];
        Piece rook = squares[kingside ? 7 : 0][rank];
        return king != null && king.getType() == PieceType.KING && king.getColor() == color && !king.hasMoved()
                && rook != null && rook.getType() == PieceType.ROOK && rook.getColor() == color && !rook.hasMoved();
    }

    /**
     * Điều kiện cấu trúc của nhập thành: còn quyền nhập thành và các ô giữa Vua và Xe đều trống.
     */
    public boolean canCastleStructurally(PieceColor color, boolean kingside) {
        if (!hasCastlingRight(color, kingside)) {
            return false;
        }
        int rank = color.homeRank();
        int[] between = kingside ? new int[]{5, 6} : new int[]{1, 2, 3};
        for (int file : between) {
            if (squares[file][rank] != null) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------ thiết lập

    /** Đặt quân lên ô (dùng khi dựng thế cờ). piece = null để xóa. */
    public void setPiece(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    /** Thiết lập số lần di chuyển (dùng khi nạp FEN để mô tả quyền nhập thành). */
    public void markMoved(Position position, int moveCount) {
        Piece p = getPiece(position);
        if (p != null) {
            p.setMoveCount(moveCount);
        }
    }

    // ------------------------------------------------------------ make / undo

    /** Thực hiện nước đi (giả định đã được kiểm tra hợp lệ). */
    public void makeMove(Move move) {
        enPassantHistory.add(enPassantTarget);
        Piece piece = move.getPiece();

        setPiece(move.getFrom(), null);
        if (move.isCapture()) {
            setPiece(move.getCapturedSquare(), null);
        }

        if (move.isPromotion()) {
            Piece promoted = PieceFactory.create(move.getPromotion(), piece.getColor());
            promoted.setMoveCount(1);
            setPiece(move.getTo(), promoted);
        } else {
            setPiece(move.getTo(), piece);
        }

        if (move.isCastling()) {
            Piece rook = getPiece(move.getRookFrom());
            setPiece(move.getRookFrom(), null);
            setPiece(move.getRookTo(), rook);
            rook.incrementMoveCount();
        }

        piece.incrementMoveCount();

        if (move.getType() == MoveType.DOUBLE_PAWN_PUSH) {
            int midRank = (move.getFrom().rank() + move.getTo().rank()) / 2;
            enPassantTarget = Position.of(move.getFrom().file(), midRank);
        } else {
            enPassantTarget = null;
        }
    }

    /** Hoàn tác chính xác nước đi vừa thực hiện gần nhất. */
    public void undoMove(Move move) {
        if (enPassantHistory.isEmpty()) {
            throw new IllegalStateException("Không có nước đi nào để hoàn tác");
        }
        Piece piece = move.getPiece();
        piece.decrementMoveCount();

        if (move.isCastling()) {
            Piece rook = getPiece(move.getRookTo());
            setPiece(move.getRookTo(), null);
            setPiece(move.getRookFrom(), rook);
            rook.decrementMoveCount();
        }

        setPiece(move.getTo(), null);
        setPiece(move.getFrom(), piece);
        if (move.isCapture()) {
            setPiece(move.getCapturedSquare(), move.getCaptured());
        }

        enPassantTarget = enPassantHistory.remove(enPassantHistory.size() - 1);
    }

    // ------------------------------------------------------------ tiện ích

    /** Bản sao sâu (deep copy) - lịch sử undo không được sao chép. */
    public Board copy() {
        Board b = new Board();
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                if (squares[f][r] != null) {
                    b.squares[f][r] = squares[f][r].copy();
                }
            }
        }
        b.enPassantTarget = enPassantTarget;
        return b;
    }

    @Override
    public String toPlacementFen() {
        StringBuilder sb = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                Piece p = squares[file][rank];
                if (p == null) {
                    empty++;
                } else {
                    if (empty > 0) {
                        sb.append(empty);
                        empty = 0;
                    }
                    sb.append(p.getFenSymbol());
                }
            }
            if (empty > 0) {
                sb.append(empty);
            }
            if (rank > 0) {
                sb.append('/');
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            sb.append(rank + 1).append(' ');
            for (int file = 0; file < 8; file++) {
                Piece p = squares[file][rank];
                sb.append(p == null ? '.' : p.getFenSymbol()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h");
        return sb.toString();
    }
}
