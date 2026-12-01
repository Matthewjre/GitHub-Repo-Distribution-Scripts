package cpsc2150.connect4.players.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link FirstValidMoveHandler}. */
class FirstValidMoveHandlerTest {

  @Test
  void test_HandleMove_returnsLowestIndexValidColumn() {
    IConnectBoard board = new ConnectBoard();
    for (int column = 0; column < 2; column++) {
      for (int row = 0; row < board.getNumRows(); row++) {
        board.dropToken(column, row % 2 == 0 ? 'A' : 'Z');
      }
    }

    IMoveHandler handler = new FirstValidMoveHandler();

    assertEquals(2, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void test_HandleMove_throwsWhenNoValidColumnExists() {
    IConnectBoard board = new ConnectBoard();
    for (int column = 0; column < board.getNumColumns(); column++) {
      for (int row = 0; row < board.getNumRows(); row++) {
        board.dropToken(column, row % 2 == 0 ? 'A' : 'Z');
      }
    }

    IMoveHandler handler = new FirstValidMoveHandler();

    assertThrows(IllegalStateException.class, () -> handler.handleMove(board, 'A', 'Z'));
  }
}
