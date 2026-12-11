import java.util.List;

/** 馬：走日字，马腿位置被占据时不能走。 */
public class Horse extends Piece {
    // 每项依次为：目标行变化、目标列变化、马腿行变化、马腿列变化。
    private static final int[][] STEPS = {
        {-2,-1,-1,0}, {-2,1,-1,0}, {2,-1,1,0}, {2,1,1,0},
        {-1,-2,0,-1}, {1,-2,0,-1}, {-1,2,0,1}, {1,2,0,1}
    };

    public Horse(Side side) { super(PieceType.HORSE, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        int row = from.getRow(), col = from.getCol();
        for (int[] step : STEPS) {
            int r = row + step[0], c = col + step[1];
            int legR = row + step[2], legC = col + step[3];
            if (inside(r, c, board) && board[legR][legC] == null)
                addIfCanLand(moves, r, c, getSide(), board);
        }
        return moves;
    }
}
