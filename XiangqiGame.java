import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 中国象棋规则核心。
 *
 * 坐标约定：
 * row = 0 是棋盘最上方（黑方底线），row = 9 是最下方（红方底线）。
 * col = 0..8 从左到右。
 *
 * 红方兵向 row 减小的方向前进；黑方卒向 row 增大的方向前进。
 */
public class XiangqiGame {
    public static final int ROWS = 10;
    public static final int COLS = 9;

    private final Piece[][] board = new Piece[ROWS][COLS];
    private Side currentTurn = Side.RED;
    private boolean gameOver = false;
    private Side winner = null;
    private final List<Move> moveHistory = new ArrayList<Move>();

    public XiangqiGame() {
        reset();
    }

    /** 恢复标准初始棋局。 */
    public final void reset() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) board[r][c] = null;
        }
        moveHistory.clear();
        currentTurn = Side.RED;
        gameOver = false;
        winner = null;

        PieceType[] backRow = {
            PieceType.ROOK, PieceType.HORSE, PieceType.ELEPHANT,
            PieceType.ADVISOR, PieceType.KING, PieceType.ADVISOR,
            PieceType.ELEPHANT, PieceType.HORSE, PieceType.ROOK
        };

        for (int c = 0; c < COLS; c++) {
            board[0][c] = createPiece(backRow[c], Side.BLACK);
            board[9][c] = createPiece(backRow[c], Side.RED);
        }

        board[0][1] = createPiece(PieceType.HORSE, Side.BLACK);
        board[0][7] = createPiece(PieceType.HORSE, Side.BLACK);
        board[9][1] = createPiece(PieceType.HORSE, Side.RED);
        board[9][7] = createPiece(PieceType.HORSE, Side.RED);

        board[2][1] = createPiece(PieceType.CANNON, Side.BLACK);
        board[2][7] = createPiece(PieceType.CANNON, Side.BLACK);
        board[7][1] = createPiece(PieceType.CANNON, Side.RED);
        board[7][7] = createPiece(PieceType.CANNON, Side.RED);

        for (int c = 0; c < COLS; c += 2) {
            board[3][c] = createPiece(PieceType.PAWN, Side.BLACK);
            board[6][c] = createPiece(PieceType.PAWN, Side.RED);
        }
    }

    /** 根据棋子类型创建对应的具体子类。 */
    private Piece createPiece(PieceType type, Side side) {
        switch (type) {
            case KING: return new King(side);
            case ADVISOR: return new Advisor(side);
            case ELEPHANT: return new Elephant(side);
            case HORSE: return new Horse(side);
            case ROOK: return new Rook(side);
            case CANNON: return new Cannon(side);
            case PAWN: return new Pawn(side);
            default: throw new IllegalArgumentException("未知棋子类型: " + type);
        }
    }

    public Piece getPieceAt(int row, int col) {
        if (!inside(row, col)) return null;
        return board[row][col];
    }

    public Piece getPieceAt(Position p) {
        if (p == null) return null;
        return getPieceAt(p.getRow(), p.getCol());
    }

    /** 返回棋盘副本，避免 GUI 意外修改底层棋盘。 */
    public Piece[][] getBoardCopy() {
        Piece[][] copy = new Piece[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            System.arraycopy(board[r], 0, copy[r], 0, COLS);
        }
        return copy;
    }

    public Side getCurrentTurn() { return currentTurn; }
    public boolean isGameOver() { return gameOver; }
    public Side getWinner() { return winner; }
    public int getMoveCount() { return moveHistory.size(); }

    public List<Move> getMoveHistory() {
        return Collections.unmodifiableList(moveHistory);
    }

    /** GUI 可以先调用此方法，显示某个棋子所有可走位置。 */
    public List<Position> getLegalMoves(int fromRow, int fromCol) {
        List<Position> result = new ArrayList<Position>();
        if (!inside(fromRow, fromCol) || gameOver) return result;

        Piece piece = board[fromRow][fromCol];
        if (piece == null || piece.getSide() != currentTurn) return result;

        for (Position p : getLegalMovesForPiece(fromRow, fromCol)) {
            result.add(p);
        }
        return result;
    }

    /** 尝试移动。成功返回 true，非法移动返回 false。 */
    public boolean move(int fromRow, int fromCol, int toRow, int toCol) {
        if (gameOver || !inside(fromRow, fromCol) || !inside(toRow, toCol)) return false;
        if (fromRow == toRow && fromCol == toCol) return false;

        Piece piece = board[fromRow][fromCol];
        if (piece == null || piece.getSide() != currentTurn) return false;

        Position target = new Position(toRow, toCol);
        if (!containsPosition(getLegalMovesForPiece(fromRow, fromCol), target)) return false;

        Piece captured = board[toRow][toCol];
        board[toRow][toCol] = piece;
        board[fromRow][fromCol] = null;

        moveHistory.add(new Move(new Position(fromRow, fromCol), target, piece, captured));
        currentTurn = currentTurn.opposite();

        if (findKing(currentTurn) == null || !hasAnyLegalMove(currentTurn)) {
            gameOver = true;
            winner = currentTurn.opposite();
        }
        return true;
    }

    public boolean move(Position from, Position to) {
        if (from == null || to == null) return false;
        return move(from.getRow(), from.getCol(), to.getRow(), to.getCol());
    }

    /** 悔棋：撤销最近一步。 */
    public boolean undo() {
        if (moveHistory.isEmpty()) return false;
        Move last = moveHistory.removeLast();

        int fr = last.getFrom().getRow();
        int fc = last.getFrom().getCol();
        int tr = last.getTo().getRow();
        int tc = last.getTo().getCol();

        board[fr][fc] = last.getMovedPiece();
        board[tr][tc] = last.getCapturedPiece();
        currentTurn = last.getMovedPiece().getSide();
        gameOver = false;
        winner = null;
        return true;
    }

    public boolean isInCheck(Side side) {
        Position king = findKing(side);
        if (king == null) return true;
        return isSquareAttacked(king.getRow(), king.getCol(), side.opposite());
    }

    public GameStatus getStatus() {
        if (gameOver) return winner == Side.RED ? GameStatus.RED_WINS : GameStatus.BLACK_WINS;
        if (isInCheck(currentTurn)) {
            return currentTurn == Side.RED ? GameStatus.RED_IN_CHECK : GameStatus.BLACK_IN_CHECK;
        }
        return currentTurn == Side.RED ? GameStatus.RED_TURN : GameStatus.BLACK_TURN;
    }

    private List<Position> getLegalMovesForPiece(int row, int col) {
        List<Position> legal = new ArrayList<Position>();
        Piece piece = board[row][col];
        if (piece == null) return legal;

        List<Position> candidates = getPseudoMoves(row, col);
        for (Position p : candidates) {
            int tr = p.getRow();
            int tc = p.getCol();
            Piece captured = board[tr][tc];

            board[tr][tc] = piece;
            board[row][col] = null;
            boolean safe = findKing(piece.getSide()) != null
                    && !isInCheck(piece.getSide());
            board[row][col] = piece;
            board[tr][tc] = captured;

            if (safe && (captured == null || captured.getType() != PieceType.KING)) {
                legal.add(p);
            }
        }
        return legal;
    }

    /**
     * 只检查棋子自身的移动方式，不检查走完后是否被将军。
     * 具体走法交给对应 Piece 子类，通过多态调用。
     */
    private List<Position> getPseudoMoves(int row, int col) {
        Piece piece = board[row][col];
        if (piece == null) return new ArrayList<Position>();
        return piece.getPseudoMoves(new Position(row, col), board);
    }

    /** 判断某方棋子是否攻击指定格子。 */
    private boolean isSquareAttacked(int row, int col, Side attacker) {
        // 将帅照面：同列且中间没有棋子时，双方将帅互相攻击。
        Position ownKing = findKing(attacker);
        if (ownKing != null && ownKing.getCol() == col) {
            int low = Math.min(ownKing.getRow(), row);
            int high = Math.max(ownKing.getRow(), row);
            boolean clear = true;
            for (int r = low + 1; r < high; r++) {
                if (board[r][col] != null) { clear = false; break; }
            }
            Piece target = board[row][col];
            if (clear && target != null && target.getType() == PieceType.KING
                    && target.getSide() != attacker) return true;
        }

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Piece p = board[r][c];
                if (p != null && p.getSide() == attacker) {
                    List<Position> attacks = getPseudoMoves(r, c);
                    if (containsPosition(attacks, new Position(row, col))) return true;
                }
            }
        }
        return false;
    }

    private Position findKing(Side side) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Piece p = board[r][c];
                if (p != null && p.getSide() == side && p.getType() == PieceType.KING) {
                    return new Position(r, c);
                }
            }
        }
        return null;
    }

    private boolean hasAnyLegalMove(Side side) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Piece p = board[r][c];
                if (p != null && p.getSide() == side
                        && !getLegalMovesForPiece(r, c).isEmpty()) return true;
            }
        }
        return false;
    }

    private boolean inPalace(int row, int col, Side side) {
        if (col < 3 || col > 5) return false;
        return side == Side.RED ? row >= 7 && row <= 9 : row >= 0 && row <= 2;
    }

    private boolean canLand(int row, int col, Side side) {
        return board[row][col] == null || board[row][col].getSide() != side;
    }

    private void add(List<Position> list, int row, int col) {
        list.add(new Position(row, col));
    }

    private boolean containsPosition(List<Position> list, Position p) {
        for (Position item : list) if (item.equals(p)) return true;
        return false;
    }

    private boolean inside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }
}
