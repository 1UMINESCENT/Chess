import java.util.List;

/** 车：沿横线或竖线移动，不能越过其他棋子。 */
public class Rook extends Piece {
    private static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};

    public Rook(Side side) { super(PieceType.ROOK, side); }

    @Override
    public List<Position> getPseudoMoves(Position from, Piece[][] board) {
        List<Position> moves = newMoveList();
        for (int[] d : DIRECTIONS) {
            int r = from.getRow() + d[0], c = from.getCol() + d[1];
            while (inside(r, c, board)) {
                if (board[r][c] == null) {
                    moves.add(new Position(r, c));
                } else {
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
