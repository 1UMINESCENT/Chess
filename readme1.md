# 中国象棋 GUI 制作说明

## 底层逻辑 API 与界面开发规范

本文档用于 GUI 制作方与中国象棋底层逻辑进行对接。项目采用 GUI
与游戏逻辑分离的设计：GUI
负责显示和交互，底层逻辑负责棋盘状态、规则判断和游戏流程。

------------------------------------------------------------------------

## 一、整体架构

### GUI 负责

-   绘制棋盘和棋子。
-   接收鼠标点击和按钮操作。
-   识别玩家选中的棋子。
-   高亮显示合法移动位置。
-   显示当前回合、将军和胜负状态。
-   实现动画、音效及其他界面效果。

### 底层逻辑 `XiangqiGame` 负责

-   保存和维护棋盘。
-   判断棋子的移动是否合法。
-   执行移动和吃子。
-   切换红黑双方回合。
-   判断将军和游戏结束。
-   实现悔棋和重新开始。

**基本原则：GUI 不直接修改底层棋盘，而是通过 `XiangqiGame`
提供的公开方法与底层逻辑交互。**

------------------------------------------------------------------------

## 二、GUI 需要创建哪些对象？

### 1. 必须创建的对象

#### （1）游戏逻辑对象 `XiangqiGame`

``` java
private XiangqiGame game = new XiangqiGame();
```

这是 GUI 最重要的对象。

注意：

-   整局游戏只需要创建一个 `XiangqiGame` 对象。
-   游戏过程中一直使用同一个对象。
-   不要在每次鼠标点击或界面刷新时重新创建游戏对象。
-   重新开始游戏时调用 `game.reset()`，而不是重新 `new XiangqiGame()`。

#### （2）Swing 界面对象

建议使用以下结构：

``` java
public class XiangqiGUI {

    private JFrame frame;
    private BoardPanel boardPanel;
    private XiangqiGame game;

    public XiangqiGUI() {
        game = new XiangqiGame();

        frame = new JFrame("中国象棋");
        boardPanel = new BoardPanel(game);

        frame.add(boardPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}
```

建议创建的 GUI 对象：

  对象                             用途
  -------------------------------- ------------------------
  `JFrame`                         主窗口
  `JPanel` / 自定义 `BoardPanel`   绘制棋盘和棋子
  `JButton`                        悔棋、重新开始等按钮
  `JLabel`                         显示当前回合和游戏状态
  `MouseAdapter`                   处理棋盘鼠标点击
  `ImageIcon` / `BufferedImage`    加载棋子图片
  `List<Position>`                 保存当前棋子的合法落点
  `Position`                       保存当前选中位置

这些对象由 GUI 制作方创建和管理。

### 2. 不需要由 GUI 创建的对象

以下内容由底层逻辑负责创建和管理：

-   棋子对象 `Piece`。
-   棋盘数组 `Piece[][]`。
-   棋子类型枚举 `PieceType`。
-   阵营枚举 `Side`。
-   游戏状态枚举 `GameStatus`。
-   走棋历史记录。

GUI 不需要自行创建棋子，也不应该通过 `new Piece(...)` 来摆放棋子。GUI
应读取底层提供的棋子对象，并根据其属性选择对应图片。

### 3. GUI 可以自行创建的辅助对象

#### `Position`

GUI 可以通过鼠标坐标创建棋盘坐标对象：

``` java
Position selectedPosition = new Position(row, col);
```

#### `List`

GUI 可以创建列表，用来保存合法移动位置：

``` java
List<Position> legalMoves = new ArrayList<>();
```

#### `Move`

正常移动时，GUI 不需要创建 `Move` 对象，直接调用：

``` java
game.move(fromRow, fromCol, toRow, toCol);
```

`Move` 类主要由底层逻辑用于记录走棋历史和实现悔棋。

------------------------------------------------------------------------

## 三、底层逻辑提供的接口

假设 GUI 已经创建：

``` java
XiangqiGame game = new XiangqiGame();
```

GUI 可以调用以下公开方法：

  -------------------------------------------------------------------------------------
  方法                 参数                     返回值             用途
  -------------------- ------------------------ ------------------ --------------------
  `getPieceAt()`       `int row, int col`       `Piece`            获取指定位置的棋子

  `getBoardCopy()`     无                       `Piece[][]`        获取当前棋盘副本

  `getCurrentTurn()`   无                       `Side`             获取当前行动方

  `getLegalMoves()`    `int row, int col`       `List<Position>`   获取合法移动位置

  `move()`             起点行、列和终点行、列   `boolean`          尝试执行移动

  `getStatus()`        无                       `GameStatus`       获取当前游戏状态

  `undo()`             无                       `boolean`          悔棋

  `reset()`            无                       `void`             重新开始

  `isGameOver()`       无                       `boolean`          判断游戏是否结束

  `getWinner()`        无                       `Side`             获取获胜方

  `getMoveCount()`     无                       `int`              获取已走步数
  -------------------------------------------------------------------------------------

### 调用示例

``` java
// 获取指定位置的棋子
Piece piece = game.getPieceAt(9, 0);

// 获取当前棋盘
Piece[][] board = game.getBoardCopy();

// 获取当前行动方
Side side = game.getCurrentTurn();

// 获取合法落点
List<Position> moves = game.getLegalMoves(9, 0);

// 执行移动
boolean success = game.move(9, 0, 8, 0);

// 获取游戏状态
GameStatus status = game.getStatus();

// 悔棋
game.undo();

// 重新开始
game.reset();
```

> 注意：以上接口签名应与交付给 GUI 制作方的当前 `XiangqiGame.java`
> 源码保持一致。若源码中的参数或返回类型不同，应以实际源码为准，不要自行猜测或重载接口。

------------------------------------------------------------------------

## 四、数据类和枚举的使用

### 1. `Position.java` ------ 棋盘坐标

表示棋盘上的一个位置。

``` java
Position position = new Position(row, col);

int row = position.getRow();
int col = position.getCol();
```

GUI 可以自行创建 `Position`
对象，用于保存选中棋子的位置，以及把鼠标坐标转换为棋盘坐标。

### 2. `Piece.java` ------ 棋子对象

GUI 通过底层逻辑获取棋子：

``` java
Piece piece = game.getPieceAt(row, col);

if (piece != null) {
    PieceType type = piece.getType();
    Side side = piece.getSide();
}
```

`Piece` 保存棋子的类型和所属阵营。GUI
通过这两个属性确定应该绘制哪张图片。

### 3. `PieceType.java` ------ 棋子类型枚举

包含七种棋子：

``` java
PieceType.KING
PieceType.ADVISOR
PieceType.ELEPHANT
PieceType.HORSE
PieceType.ROOK
PieceType.CANNON
PieceType.PAWN
```

GUI 可以根据不同的 `PieceType` 选择对应的棋子图片。

### 4. `Side.java` ------ 阵营枚举

包含：

``` java
Side.RED
Side.BLACK
```

用于区分红方和黑方。该枚举还提供：

``` java
side.opposite();
```

可以获取另一方阵营。不过 GUI
通常只需要读取当前阵营，不需要自行切换回合。

### 5. `GameStatus.java` ------ 游戏状态枚举

当前定义：

``` java
GameStatus.RED_TURN
GameStatus.BLACK_TURN
GameStatus.RED_IN_CHECK
GameStatus.BLACK_IN_CHECK
GameStatus.RED_WINS
GameStatus.BLACK_WINS
```

GUI 可以根据这些状态显示：

-   轮到红方行动。
-   轮到黑方行动。
-   红方被将军。
-   黑方被将军。
-   红方获胜。
-   黑方获胜。

建议使用 `switch` 处理：

``` java
switch (game.getStatus()) {
    case RED_TURN:
        // 显示红方回合
        break;
    case BLACK_TURN:
        // 显示黑方回合
        break;
    case RED_IN_CHECK:
        // 显示红方被将军
        break;
    case BLACK_IN_CHECK:
        // 显示黑方被将军
        break;
    case RED_WINS:
        // 显示红方获胜
        break;
    case BLACK_WINS:
        // 显示黑方获胜
        break;
}
```

------------------------------------------------------------------------

## 五、鼠标点击和移动流程

建议按照以下流程实现：

1.  获取鼠标点击的屏幕坐标。
2.  将屏幕坐标转换成棋盘坐标 `row` 和 `col`。
3.  调用 `getPieceAt(row, col)`，检查该位置是否存在棋子。
4.  调用 `getCurrentTurn()`，判断棋子是否属于当前行动方。
5.  保存选中棋子的位置。
6.  调用 `getLegalMoves(row, col)`，获取合法移动位置。
7.  将合法位置高亮显示。
8.  玩家点击目标位置后，调用 `move(fromRow, fromCol, toRow, toCol)`。
9.  如果返回 `true`，清除选中状态并刷新棋盘。
10. 更新回合提示和游戏状态。

### 示例

``` java
// 玩家选中一个棋子
Position selected = new Position(9, 0);

// 获取合法落点
List<Position> legalMoves =
        game.getLegalMoves(
                selected.getRow(),
                selected.getCol()
        );

// 玩家选择目标位置后
boolean success = game.move(9, 0, 8, 0);

if (success) {
    // 清除选中状态
    // 清除合法位置高亮
    // 刷新棋盘
}
```

GUI 显示的合法位置只是交互提示。真正移动时，必须调用
`move()`，由底层再次验证。

------------------------------------------------------------------------

## 六、棋盘坐标与绘制规则

底层棋盘为 **10 行 × 9 列**。

-   `row`：行号，范围 0--9，从上到下。
-   `col`：列号，范围 0--8，从左到右。
-   `(0, 0)`：棋盘左上角。
-   `(9, 8)`：棋盘右下角。
-   `null`：该位置没有棋子。

方向约定：

-   黑方棋子位于棋盘上方。
-   红方棋子位于棋盘下方。
-   红方兵向 row 减小的方向前进。
-   黑方卒向 row 增大的方向前进。

屏幕像素坐标与棋盘坐标不是同一种坐标。GUI 必须自行完成转换。

建议按照棋盘交叉点绘制棋子，而不是将棋盘理解为普通的 10 × 9 方格。

------------------------------------------------------------------------

## 七、重要限制和注意事项

1.  不允许直接修改底层的 `Piece[][]` 棋盘。
2.  不允许通过修改数组元素来实现移动。
3.  不要在 GUI 中重新编写棋子的移动规则。
4.  不要自行切换红黑双方回合。
5.  不要自行判断将军、胜负和游戏结束。
6.  使用 `getLegalMoves()` 获取高亮位置。
7.  使用 `move()` 执行实际移动。
8.  移动成功、悔棋或重新开始后，需要刷新界面。
9.  不要在普通界面更新时重新创建 `XiangqiGame`。
10. 不要修改从底层获取的 `Piece` 对象属性。

特别注意：`getBoardCopy()`
返回的是一个新的二维数组，但数组内的棋子仍然是原来的对象。因此，GUI
应当只读取这些对象的信息，不要修改它们。

------------------------------------------------------------------------

## 八、推荐 GUI 类结构

``` text
XiangqiGUI
    |
    |-- XiangqiGame
    |
    |-- JFrame
    |
    |-- BoardPanel
    |      |
    |      |-- drawBoard()
    |      |-- drawPieces()
    |      |-- drawHighlights()
    |      |-- handleMouseClick()
    |
    |-- StatusPanel
    |      |
    |      |-- displayCurrentTurn()
    |      |-- displayGameStatus()
    |
    |-- ControlPanel
           |
           |-- undoButton
           |-- resetButton
```

这是建议的 GUI 组织结构，开发者可以根据需要调整，只要保持 GUI
与底层逻辑的职责分离即可。

------------------------------------------------------------------------

## 九、双方职责总结

  工作内容              负责方
  --------------------- ----------
  创建并维护游戏对象    GUI
  创建 Swing 界面对象   GUI
  加载棋子图片          GUI
  绘制棋盘和棋子        GUI
  转换鼠标坐标          GUI
  记录当前选中棋子      GUI
  高亮合法移动位置      GUI
  判断移动是否合法      底层逻辑
  执行移动和吃子        底层逻辑
  切换回合              底层逻辑
  判断将军和胜负        底层逻辑
  悔棋和重置            底层逻辑
  刷新界面              GUI

**核心原则：GUI
告诉底层逻辑玩家想做什么，底层逻辑决定能不能做以及如何更新棋局，GUI
再负责显示更新后的结果。**
