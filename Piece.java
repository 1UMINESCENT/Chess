import java.util.ArrayList;
import java.util.List;

/**
 * 所有棋子的抽象父类。
 * 负责保存共有属性，并定义每种棋子都必须实现的走法接口。
 */
public abstract class Piece {
    private final PieceType type;
    private final Side side;

    protected Piece(PieceType type, Side side) {
        if (type == null || side == null) {
            throw new IllegalArgumentException("棋子类型和阵营不能为 null");
        }
        this.type = type;
        this.side = side;
    }

    public PieceType getType() { return type; }
    public Side getSide() { return side; }

    /** 返回不考虑己方将帅安全性的候选走法，由 XiangqiGame 进一步过滤。 */
    public abstract List<Position> getPseudoMoves(Position from, Piece[][] board);

    protected static boolean inside(int row, int col, Piece[][] board) {
        return row >= 0 && row < board.length
                && col >= 0 && col < board[0].length;
    }

    protected static boolean canLand(int row, int col, Side side, Piece[][] board) {
        return inside(row, col, board)
                && (board[row][col] == null || board[row][col].getSide() != side);
    }

    protected static boolean inPalace(int row, int col, Side side) {
        if (col < 3 || col > 5) return false;
        return side == Side.RED ? row >= 7 && row <= 9 : row >= 0 && row <= 2;
    }

    protected static void addIfCanLand(List<Position> moves, int row, int col,
                                       Side side, Piece[][] board) {
        if (canLand(row, col, side, board)) moves.add(new Position(row, col));
    }

    protected static List<Position> newMoveList() {
        return new ArrayList<Position>();
    }

    @Override
    public String toString() {
        return side + "_" + type;
    }
}
