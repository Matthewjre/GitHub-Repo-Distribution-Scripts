package cpsc2150.connect4.players.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link BlockingMoveHandler}. */
class BlockingMoveHandlerTest {

  @Test
  void test_HandleMove_returnsImmediateBlockingColumnAndLeavesBoardUnchanged() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(1, 'Z');
    board.dropToken(2, 'Z');
    String before = board.toString();

    IMoveHandler handler = new BlockingMoveHandler();

    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
    assertEquals(before, board.toString());
  }

  @Test
  void choosesTheLowerOfTwoImmediateWinningColumns() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(2, 'Z');
    board.dropToken(3, 'Z');
    board.dropToken(4, 'Z');
    IMoveHandler handler = new BlockingMoveHandler();

    assertEquals(1, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_delegatesWhenNoBlockIsRequired() {
    IConnectBoard board = new ConnectBoard();
    IMoveHandler handler = new BlockingMoveHandler();
    handler.setNext(new FirstValidMoveHandler());

    assertEquals(0, handler.handleMove(board, 'A', 'Z'));
  }
}
