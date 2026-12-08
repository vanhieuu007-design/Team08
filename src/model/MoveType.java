package model;

/**
 * Phân loại nước đi để Board biết cách thực hiện / hoàn tác.
 */
public enum MoveType {
    NORMAL,
    DOUBLE_PAWN_PUSH,
    EN_PASSANT,
    CASTLE_KINGSIDE,
    CASTLE_QUEENSIDE,
    PROMOTION;

    public boolean isCastling() {
        return this == CASTLE_KINGSIDE || this == CASTLE_QUEENSIDE;
    }
}
