package cpsc2150.connect4.players;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link RandomAIPlayer}. */
class RandomAIPlayerTest {

  @Test
  void test_Constructor_storesArbitraryAlphabeticPieces() {
    RandomAIPlayer player = new RandomAIPlayer("Computer", 'A', 'Z');

    assertEquals("Computer", player.getName());
    assertEquals('A', player.getToken());
    assertEquals('Z', player.getOpponentToken());
  }

  @Test
  void test_GetMove_returnsAValidColumn() {
    IConnectBoard board = new ConnectBoard();
    RandomAIPlayer player = new RandomAIPlayer("Computer", 'A', 'Z');

    int move = player.getMove(board);

    assertTrue(board.canDropInColumn(move));
  }

  @Test
  void test_GetMove_doesNotSelectAFullColumn() {
    IConnectBoard board = new ConnectBoard();
    for (int row = 0; row < board.getNumRows(); row++) {
      board.dropToken(0, 'Z');
    }

    RandomAIPlayer player = new RandomAIPlayer("Computer", 'A', 'Z');

    for (int attempt = 0; attempt < 25; attempt++) {
      int move = player.getMove(board);
      assertTrue(move > 0);
      assertTrue(board.canDropInColumn(move));
    }
  }
}
