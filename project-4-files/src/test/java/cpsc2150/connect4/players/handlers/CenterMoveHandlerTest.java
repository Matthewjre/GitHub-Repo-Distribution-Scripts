package cpsc2150.connect4.players.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link CenterMoveHandler}. */
class CenterMoveHandlerTest {

  @Test
  void test_HandleMove_returnsMiddleColumnForOddWidthBoard() {
    IConnectBoard board = new ConnectBoard();
    IMoveHandler handler = new CenterMoveHandler();

    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_returnsLowerCenterFirstForEvenWidthBoard() {
    IConnectBoard board = new ConnectBoard(6, 8, 4);
    IMoveHandler handler = new CenterMoveHandler();

    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_triesHigherCenterWhenLowerCenterIsFull() {
    IConnectBoard board = new ConnectBoard(6, 8, 4);
    for (int row = 0; row < board.getNumRows(); row++) {
      board.dropToken(3, row % 2 == 0 ? 'A' : 'Z');
    }

    IMoveHandler handler = new CenterMoveHandler();

    assertEquals(4, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_delegatesWhenCenterColumnsAreFull() {
    IConnectBoard board = new ConnectBoard();
    for (int row = 0; row < board.getNumRows(); row++) {
      board.dropToken(3, row % 2 == 0 ? 'A' : 'Z');
    }

    IMoveHandler handler = new CenterMoveHandler();
    handler.setNext(new FirstValidMoveHandler());

    assertEquals(0, handler.handleMove(board, 'A', 'Z'));
  }
}
