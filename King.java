import java.util.List;

/** 将/帅：九宫内横竖走一步；将帅照面由 XiangqiGame 统一检测。 */
public class King extends Piece {
    private static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};

    public King(Side side) { super(PieceType.KING, side); }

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
