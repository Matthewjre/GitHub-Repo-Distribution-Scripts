package cpsc2150.connect4.players.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for scoring a playable extension on one side of its landing cell. */
class RunExtensionMoveHandlerTest {
  @Test
  void attacksTheLongestSingleRunInsteadOfAddingOppositeSides() {
    IConnectBoard board = new ConnectBoard(6, 9, 6);
    for (int col : new int[] {0, 1, 3, 4, 8}) {
      board.dropToken(col, 'A');
    }
    board.dropToken(8, 'A');
    board.dropToken(8, 'A');
    String before = board.toString();

    IMoveHandler handler = new RunExtensionMoveHandler('A', 1);

    // Column 2 touches two on each side. Column 8 touches three below its landing cell.
    assertEquals(8, handler.handleMove(board, 'A', 'Z'));
    assertEquals(before, board.toString());
  }

  @Test
  void blocksTheLargestQualifyingThreatEvenWhenASmallerOneIsFurtherLeft() {
    IConnectBoard board = new ConnectBoard(6, 7, 6);
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(6, 'Z');
    board.dropToken(6, 'Z');
    board.dropToken(6, 'Z');

    IMoveHandler handler = new RunExtensionMoveHandler('Z', 2);

    assertEquals(6, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void breaksEqualScoresByLowestPlayableColumn() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(2, 'Z');
    board.dropToken(3, 'Z');
    IMoveHandler handler = new RunExtensionMoveHandler('Z', 2);

    assertEquals(1, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void countsAnAscendingDiagonalFromTheLegalLandingCell() {
    IConnectBoard board = new ConnectBoard(6, 8, 6);
    board.dropToken(2, 'A');
    board.dropToken(3, 'Z');
    board.dropToken(3, 'A');
    board.dropToken(4, 'Z');
    board.dropToken(4, 'Z');
    IMoveHandler handler = new RunExtensionMoveHandler('A', 2);

    assertEquals(4, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void countsTheOtherDiagonalWhenSelectingABlock() {
    IConnectBoard board = new ConnectBoard(6, 8, 6);
    board.dropToken(5, 'Z');
    board.dropToken(4, 'A');
    board.dropToken(4, 'Z');
    board.dropToken(3, 'A');
    board.dropToken(3, 'A');
    IMoveHandler handler = new RunExtensionMoveHandler('Z', 2);

    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
  }

  @Test
  void delegatesWhenGravityMakesTheEndOfARunUnreachable() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'A');
    board.dropToken(0, 'Z');
    board.dropToken(1, 'A');
    board.dropToken(1, 'Z');
    String before = board.toString();
    IMoveHandler handler = new RunExtensionMoveHandler('Z', 2);
    handler.setNext(new CenterMoveHandler());

    // Z has a pair in row 1, but a drop in column 2 would land in row 0.
    assertEquals(3, handler.handleMove(board, 'A', 'Z'));
    assertEquals(before, board.toString());
  }

  @Test
  void anUnhandledRequestWithoutASuccessorThrows() {
    IMoveHandler handler = new RunExtensionMoveHandler('Z', 2);
    assertThrows(IllegalStateException.class, () -> handler.handleMove(new ConnectBoard(), 'A', 'Z'));
  }
}
