import java.util.List;

/** 兵/卒：向前一步；过河后可以左右移动一步，不能后退。 */
public class Pawn extends Piece {
    public Pawn(Side side) { super(PieceType.PAWN, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        int row = from.getRow(), col = from.getCol();
        int forward = getSide() == Side.RED ? -1 : 1;
        addIfCanLand(moves, row + forward, col, getSide(), board);

        boolean crossedRiver = getSide() == Side.RED ? row <= 4 : row >= 5;
        if (crossedRiver) {
            addIfCanLand(moves, row, col - 1, getSide(), board);
            addIfCanLand(moves, row, col + 1, getSide(), board);
        }
        return moves;
    }
}
