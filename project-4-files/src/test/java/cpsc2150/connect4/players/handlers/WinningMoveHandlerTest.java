package cpsc2150.connect4.players.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link WinningMoveHandler}. */
class WinningMoveHandlerTest {

  @Test
  void test_HandleMove_returnsImmediateWinningColumnAndLeavesBoardUnchanged() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'A');
    board.dropToken(1, 'A');
    board.dropToken(2, 'A');
    String before = board.toString();

    IMoveHandler handler = new WinningMoveHandler();

    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
    assertEquals(before, board.toString());
  }

  @Test
  void choosesTheLowerOfTwoImmediateWinningColumns() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(2, 'A');
    board.dropToken(3, 'A');
    board.dropToken(4, 'A');
    IMoveHandler handler = new WinningMoveHandler();

    assertEquals(1, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_delegatesWhenNoWinningMoveExists() {
    IConnectBoard board = new ConnectBoard();
    IMoveHandler handler = new WinningMoveHandler();
    handler.setNext(new FirstValidMoveHandler());

    assertEquals(0, handler.handleMove(board, 'A', 'Z'));
  }
}
