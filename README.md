# 中国象棋 Java 逻辑项目（面向对象版）

这份 README 的目标是让你能看懂项目各部分的职责，并且知道**以后要修改规则或增加功能时，应该改哪个文件**。

项目目前只包含游戏底层逻辑，不包含 GUI。界面可以通过 `XiangqiGame` 提供的方法读取棋盘、获取可走位置和执行移动。

---

## 1. 先理解整体结构

### 1.1 棋子的继承关系

七种棋子都直接继承抽象父类 `Piece`，它们之间是平级关系，并不是一个棋子继承另一个棋子：

```text
                    Piece（抽象父类）
          ┌──────────┼──────────┬──────────┐
          │          │          │          │
         King     Advisor    Elephant    Horse
          │          │          │          │
         Rook      Cannon      Pawn
```

上图只是为了展示七个子类都继承 `Piece`。实际关系是：

```text
Piece
 ├── King
 ├── Advisor
 ├── Elephant
 ├── Horse
 ├── Rook
 ├── Cannon
 └── Pawn
```

例如，`Horse extends Piece` 表示 `Horse` 是 `Piece` 的子类。

每个棋子对象都拥有父类中的共同属性：
- `type`：棋子类型，例如 `HORSE`、`ROOK`。
- `side`：所属阵营，`RED` 或 `BLACK`。

每个子类则负责实现自己的走法。

### 1.2 文件分别负责什么

| 文件 | 作用 | 通常在什么情况下修改 |
|---|---|---|
| `Piece.java` | 所有棋子的抽象父类；保存共同属性并定义统一走法方法 | 要给所有棋子增加共同属性或辅助方法 |
| `King.java` | 将/帅的走法 | 修改将帅的移动规则 |
| `Advisor.java` | 士/仕的走法 | 修改士的移动规则 |
| `Elephant.java` | 象/相的走法 | 修改象的移动规则 |
| `Horse.java` | 马的走法 | 修改马腿或马的移动规则 |
| `Rook.java` | 车的走法 | 修改车的移动规则 |
| `Cannon.java` | 炮的走法 | 修改炮架或炮的移动规则 |
| `Pawn.java` | 兵/卒的走法 | 修改兵卒前进、过河规则 |
| `XiangqiGame.java` | 棋盘、初始化、轮次、完整合法性判断、将军检测、胜负、悔棋 | 修改整局游戏流程或棋盘规则 |
| `PieceType.java` | 棋子类型枚举 | 新增一种棋子类型时 |
| `Side.java` | 红黑双方及阵营切换 | 修改阵营相关定义时 |
| `Position.java` | 棋盘坐标对象 | 修改坐标表示方式时 |
| `Move.java` | 一步棋的记录，供悔棋和历史记录使用 | 修改走棋记录内容时 |
| `GameStatus.java` | 当前轮次、将军和胜负状态 | 增加或调整对外状态时 |

---

## 2. 棋盘坐标怎么理解

棋盘使用二维数组 `Piece[][] board`，大小为 **10 行 × 9 列**。

- `row` 表示行，范围是 `0` 到 `9`。
- `col` 表示列，范围是 `0` 到 `8`。
- 左上角是 `board[0][0]`。
- 右下角是 `board[9][8]`。
- `board[row][col] == null` 表示该位置没有棋子。

```text
       col 0  1  2  3  4  5  6  7  8
row 0      黑方底线
row 1
row 2      黑方炮所在行
row 3      黑方兵所在行
row 4
           -------- 河界 --------
row 5
row 6      红方兵所在行
row 7      红方炮所在行
row 8
row 9      红方底线
```

本项目的方向约定：

- 红方在棋盘下方，红方兵向 `row` 减小的方向前进。
- 黑方在棋盘上方，黑方卒向 `row` 增大的方向前进。
- 红方九宫范围：`row = 7..9`、`col = 3..5`。
- 黑方九宫范围：`row = 0..2`、`col = 3..5`。

**注意：** 数组行号增加的方向是向下，不是向上。修改走法时尤其要注意这一点。

---

## 3. 最重要的设计：棋子自己计算走法

### 3.1 `Piece` 父类

打开 `Piece.java`，可以看到：

```java
public abstract class Piece {
    private final PieceType type;
    private final Side side;

    // 构造方法、getType()、getSide() 等共同内容

    public abstract List<Position> getPseudoMoves(
        Position from, Piece[][] board
    );
}
```

这里有几个重点：

1. `abstract class` 表示抽象类，不能直接 `new Piece(...)` 创建对象。
2. `private final` 表示这些共同属性只能在构造时赋值，之后不能重新赋值。
3. `getPseudoMoves(...)` 是抽象方法，没有统一的具体实现。
4. 每个棋子子类都必须重写这个方法，提供自己的走法。

`Piece` 还提供了一些 `protected` 辅助方法，供子类重复使用：

| 方法 | 用途 |
|---|---|
| `inside(row, col, board)` | 判断坐标是否在棋盘内 |
| `canLand(row, col, side, board)` | 判断目标位置是否为空或属于对方 |
| `inPalace(row, col, side)` | 判断位置是否在指定阵营的九宫内 |
| `addIfCanLand(...)` | 目标位置可以落子时，把它加入走法列表 |
| `newMoveList()` | 创建一个新的走法列表 |

`protected` 可以简单理解为：子类可以使用这些方法，其他无关类不能随意使用。

### 3.2 一个具体例子：马

打开 `Horse.java`：

```java
public class Horse extends Piece {
    public Horse(Side side) {
        super(PieceType.HORSE, side);
    }

    @Override
    public List<Position> getPseudoMoves(
            Position from, Piece[][] board) {

        List<Position> moves = newMoveList();

        // 根据马的移动方向检查目标位置和马腿

        return moves;
    }
}
```

理解这段代码：

- `extends Piece`：马继承棋子父类。
- `super(...)`：调用父类构造方法，设置棋子类型和阵营。
- `@Override`：表示重写父类的方法。
- `moves`：保存马可以到达的目标位置。
- `return moves`：把计算结果交还给调用者。

当前 `Horse.java` 使用 `STEPS` 数组保存八种日字走法。每一种走法同时记录目标位置变化和马腿位置变化，因此能够检查蹩马腿。

其他子类采用类似结构，只是具体规则不同。

### 3.3 什么是 `getPseudoMoves`？

这里的 `Pseudo` 可以理解为“初步候选”。

它只检查棋子自己的移动规则，例如：
- 马是否蹩腿。
- 象眼是否被堵。
- 炮是否有炮架。
- 目标位置是否有己方棋子。

它**不负责判断走完之后自己的将帅是否仍然安全**。

完整合法性由 `XiangqiGame` 继续检查。这种分工很重要：棋子子类只需要关心自身走法，不需要各自重复实现整局游戏的将军判断。

---

## 4. `XiangqiGame` 如何调用各个棋子？

这是理解多态最重要的地方。

### 4.1 创建棋子

在 `XiangqiGame.java` 中找到：

```java
private Piece createPiece(PieceType type, Side side)
```

这个方法根据类型创建真正的子类对象：

```java
case HORSE:
    return new Horse(side);
case ROOK:
    return new Rook(side);
```

虽然方法的返回类型是 `Piece`，但实际创建出来的对象可以是 `Horse`、`Rook` 或其他子类。

如果以后增加一种棋子，除了创建对应的子类，还需要在这里增加创建分支。

### 4.2 多态调用走法

在 `XiangqiGame.java` 中找到：

```java
private List<Position> getPseudoMoves(int row, int col) {
    Piece piece = board[row][col];

    if (piece == null) {
        return new ArrayList<Position>();
    }

    return piece.getPseudoMoves(
        new Position(row, col), board
    );
}
```

这里没有写：

```java
if (piece.getType() == PieceType.HORSE) {
    // 调用马的规则
}
```

因为 Java 会根据 `piece` 实际指向的对象，自动调用对应子类重写的方法。

例如：
- 如果 `piece` 实际是 `Horse`，就执行 `Horse.getPseudoMoves()`。
- 如果 `piece` 实际是 `Cannon`，就执行 `Cannon.getPseudoMoves()`。

这就是**多态**。以后增加棋子时，不需要在这里再写一长串类型判断。

### 4.3 从候选走法到完整合法走法

一次走法检查大致经过以下过程：

```text
GUI 请求某个棋子的可走位置
              |
              v
       XiangqiGame
              |
              v
     获取棋盘上的 Piece 对象
              |
              v
  调用该对象的 getPseudoMoves()
              |
              v
     得到棋子自身的候选走法
              |
              v
   临时模拟每一个候选移动
              |
              v
   检查移动后己方是否仍然安全
              |
        ┌─────┴─────┐
        |           |
       安全         不安全
        |           |
     保留走法      排除走法
        |           |
        └─────┬─────┘
              v
       返回合法走法列表
```

因此，GUI 应该调用 `getLegalMoves()`，而不是直接调用某个子类的 `getPseudoMoves()`。

---

## 5. 如果我要修改规则，应该改哪里？

### 情况 A：修改某一种棋子的走法

例如，想修改马的蹩腿规则：

1. 打开 `Horse.java`。
2. 找到 `getPseudoMoves()`。
3. 找到检查马腿的位置：

```java
if (inside(r, c, board) && board[legR][legC] == null)
```

4. 修改这里的判断条件。
5. 运行测试，检查马的正常移动和蹩腿情况。

修改其他棋子时也采用相同思路：

| 想修改的规则 | 打开的文件 |
|---|---|
| 将帅移动范围 | `King.java` |
| 士斜走规则 | `Advisor.java` |
| 象眼、象不过河 | `Elephant.java` |
| 马腿、日字走法 | `Horse.java` |
| 车的直线移动 | `Rook.java` |
| 炮架与吃子 | `Cannon.java` |
| 兵卒前进、过河 | `Pawn.java` |

### 情况 B：修改整局游戏规则

例如：
- 修改红黑双方的行动顺序。
- 修改悔棋逻辑。
- 修改将军检测。
- 修改胜负条件。
- 修改棋盘初始布局。

这些都应该优先在 `XiangqiGame.java` 中寻找对应方法，而不是放进某一个棋子子类。

常用方法：

| 方法 | 作用 |
|---|---|
| `reset()` | 清空棋盘并恢复初始布局 |
| `createPiece()` | 根据类型创建具体棋子对象 |
| `getLegalMoves()` | 获取当前棋子的完整合法走法 |
| `move()` | 执行移动并切换回合 |
| `undo()` | 撤销上一步 |
| `isInCheck()` | 判断某一方是否被将军 |
| `getStatus()` | 获取当前游戏状态 |
| `getLegalMovesForPiece()` | 过滤掉会导致己方将帅不安全的走法 |
| `isSquareAttacked()` | 判断一个位置是否被对方攻击 |
| `findKing()` | 寻找指定阵营的将帅 |
| `hasAnyLegalMove()` | 判断指定阵营是否还有合法走法 |

### 情况 C：增加一种新棋子

假设你想增加一种名为 `NewPiece` 的棋子，可以按这个顺序做：

1. 在 `PieceType.java` 中增加一个枚举值。
2. 新建 `NewPiece.java`。
3. 让它继承 `Piece`：

```java
public class NewPiece extends Piece {

    public NewPiece(Side side) {
        super(PieceType.NEW_PIECE, side);
    }

    @Override
    public List<Position> getPseudoMoves(
            Position from, Piece[][] board) {

        List<Position> moves = newMoveList();

        // 在这里编写新棋子的移动规则

        return moves;
    }
}
```

4. 在 `XiangqiGame.createPiece()` 中增加创建分支。
5. 如果要让新棋子出现在初始棋盘，还要修改 `reset()`。
6. 编写测试，确认移动、吃子、被将军和悔棋等行为正常。

注意：示例中的 `NEW_PIECE` 只是占位名称，真正使用时要替换成你在 `PieceType` 中添加的枚举值。

---

## 6. GUI 应该怎么使用这些类？

GUI 不应该直接修改 `board` 数组。建议只通过 `XiangqiGame` 的公开方法与逻辑层交互。

```java
// 创建游戏
XiangqiGame game = new XiangqiGame();

// 读取某个位置的棋子
Piece piece = game.getPieceAt(row, col);

// 读取棋盘副本
Piece[][] board = game.getBoardCopy();

// 获取当前行动方
Side side = game.getCurrentTurn();

// 获取某个棋子的合法落点，用于高亮
List<Position> moves = game.getLegalMoves(row, col);

// 执行移动
boolean success = game.move(fromRow, fromCol, toRow, toCol);

// 获取游戏状态
GameStatus status = game.getStatus();

// 悔棋或重新开始
game.undo();
game.reset();
```

### 为什么使用 `getBoardCopy()`？

它返回一个新的二维数组，避免 GUI 意外替换底层棋盘中的棋子。

不过，数组中的棋子对象本身仍然是原来的对象。当前 `Piece` 的属性是只读的，因此 GUI 不应尝试修改棋子对象，而应通过 `move()` 改变棋盘。

---

## 7. 如何编译和运行？

当前代码没有使用 `package`，因此可以把所有 `.java` 文件放在同一个源代码目录中。

在该目录打开终端：

```bash
javac *.java
```

如果没有报错，说明 Java 编译通过。

目前项目没有单独的 `main()` 测试入口，因此它是一个逻辑类库，不能直接通过 `java XiangqiGame` 启动图形游戏。你可以在 GUI 主程序或临时测试类中创建 `XiangqiGame` 对象来调用它。

---

## 8. 修改代码时建议遵循的原则

1. **棋子自己的规则放在自己的子类中。** 不要重新把七种棋子的走法写回 `XiangqiGame`。
2. **共用的属性和辅助方法放在 `Piece` 中。** 不要在七个子类里重复写相同的代码。
3. **整局游戏的规则放在 `XiangqiGame` 中。** 例如轮次、将军、胜负和悔棋。
4. **GUI 只负责显示和接收操作。** 不要让 GUI 自己判断棋子能不能走。
5. **修改后至少测试正常移动、吃子、非法移动和悔棋。** 如果改动涉及将军规则，还要测试将帅安全。

---

## 9. 当前版本已实现的规则

- 10 × 9 标准棋盘和初始布局。
- 七类棋子的基本移动规则。
- 马腿、象眼、象不过河。
- 士和将帅的九宫限制。
- 炮架规则。
- 兵卒过河后可以横向移动。
- 将帅照面检测。
- 禁止走棋后己方将帅仍处于被将军状态。
- 无合法棋步时判负。
- 走棋记录和悔棋。

**学习重点：** 这个项目最值得理解的是 `Piece`、七个棋子子类和 `XiangqiGame` 之间的关系。先读懂 `Horse.java` 的继承和重写，再对照 `XiangqiGame.getPseudoMoves()` 看多态是怎样工作的，最后再看完整合法走法的过滤过程。
