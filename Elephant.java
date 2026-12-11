import java.util.List;

/** 象/相：斜走两格，不能越过河界，且不能塞象眼。 */
public class Elephant extends Piece {
    private static final int[][] DIRECTIONS = {{-2,-2},{-2,2},{2,-2},{2,2}};

    public Elephant(Side side) { super(PieceType.ELEPHANT, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        int row = from.getRow(), col = from.getCol();
        for (int[] d : DIRECTIONS) {
            int r = row + d[0], c = col + d[1];
            int eyeR = row + d[0] / 2, eyeC = col + d[1] / 2;
            boolean ownSide = getSide() == Side.RED ? r >= 5 : r <= 4;
            if (inside(r, c, board) && board[eyeR][eyeC] == null && ownSide)
                addIfCanLand(moves, r, c, getSide(), board);
        }
        return moves;
    }
}
