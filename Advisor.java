import java.util.List;

/** 士/仕：九宫内斜走一步。 */
public class Advisor extends Piece {
    private static final int[][] DIRECTIONS = {{-1,-1},{-1,1},{1,-1},{1,1}};

    public Advisor(Side side) { super(PieceType.ADVISOR, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        int row = from.getRow(), col = from.getCol();
        for (int[] d : DIRECTIONS) {
            int r = row + d[0], c = col + d[1];
            if (inside(r, c, board) && inPalace(r, c, getSide()))
                addIfCanLand(moves, r, c, getSide(), board);
        }
        return moves;
    }
}
