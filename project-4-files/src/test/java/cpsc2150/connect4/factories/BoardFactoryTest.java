package cpsc2150.connect4.factories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.config.BoardType;
import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.ConnectBoardMem;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Tests for {@link BoardFactory}. */
class BoardFactoryTest {
  private final BoardFactory factory = new BoardFactory();

  @Test
  void createsDefaultArrayBoardFromDefaultBuilderOutput() {
    BoardConfig config = new BoardConfig.Builder().build();

    IConnectBoard board = factory.createBoard(config);

    assertInstanceOf(ConnectBoard.class, board);
    assertEquals(IConnectBoard.DEFAULT_ROWS, board.getNumRows());
    assertEquals(IConnectBoard.DEFAULT_COLS, board.getNumColumns());
    assertEquals(IConnectBoard.DEFAULT_WIN_LENGTH, board.getNumToWin());
  }

  @Test
  void createsCustomArrayBoard() {
    BoardConfig config =
        new BoardConfig.Builder()
            .setRows(9)
            .setColumns(5)
            .setNumberToWin(4)
            .setBoardType(BoardType.ARRAY)
            .build();

    IConnectBoard board = factory.createBoard(config);

    assertInstanceOf(ConnectBoard.class, board);
    assertEquals(9, board.getNumRows());
    assertEquals(5, board.getNumColumns());
    assertEquals(4, board.getNumToWin());
  }

  @Test
  void createsCustomMemoryBoard() {
    BoardConfig config =
        new BoardConfig.Builder()
            .setRows(3)
            .setColumns(8)
            .setNumberToWin(5)
            .setBoardType(BoardType.MEMORY)
            .build();

    IConnectBoard board = factory.createBoard(config);

    assertInstanceOf(ConnectBoardMem.class, board);
    assertEquals(3, board.getNumRows());
    assertEquals(8, board.getNumColumns());
    assertEquals(5, board.getNumToWin());
  }

  @Test
  void rotationEnabledLeavesNewBoardInStartingOrientation() {
    BoardConfig config =
        new BoardConfig.Builder().setBoardType(BoardType.MEMORY).setRotationEnabled(true).build();

    IConnectBoard board = factory.createBoard(config);

    assertEquals(IConnectBoard.DEFAULT_ROWS, board.getNumRows());
    assertEquals(IConnectBoard.DEFAULT_COLS, board.getNumColumns());
  }

  @Test
  void rejectsNullConfiguration() {
    assertThrows(IllegalArgumentException.class, () -> factory.createBoard(null));
  }
}
