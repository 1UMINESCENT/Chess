import java.util.List;

/** 炮：不隔子时走空位；隔一个炮架后才能吃对方棋子。 */
public class Cannon extends Piece {
    private static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};

    public Cannon(Side side) { super(PieceType.CANNON, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        for (int[] d : DIRECTIONS) {
            int r = from.getRow() + d[0], c = from.getCol() + d[1];
            boolean screenFound = false;
            while (inside(r, c, board)) {
                if (!screenFound) {
                    if (board[r][c] == null) {
                        moves.add(new Position(r, c));
                    } else {
                        screenFound = true;
                    }
                } else if (board[r][c] != null) {
                    if (board[r][c].getSide() != getSide())
                        moves.add(new Position(r, c));
                    break;
                }
                r += d[0];
                c += d[1];
            }
        }
        return moves;
    }
}
