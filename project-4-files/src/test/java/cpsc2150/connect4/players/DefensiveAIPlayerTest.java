package cpsc2150.connect4.players;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.ConnectBoardMem;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for the complete defensive chain. */
class DefensiveAIPlayerTest {
  private void assertMove(IConnectBoard board, int expectedColumn) {
    String before = board.toString();
    IPlayer player = new DefensiveAIPlayer("Computer", 'A', 'Z');

    assertEquals(expectedColumn, player.getMove(board));
    assertEquals(before, board.toString());
  }

  @Test
  void takesItsOwnGapWinBeforeBlockingAnOpponentWin() {
    IConnectBoard board = new ConnectBoard();
    for (int row = 0; row < 3; row++) {
      board.dropToken(0, 'Z');
    }
    board.dropToken(3, 'A');
    board.dropToken(4, 'A');
    board.dropToken(6, 'A');

    assertMove(board, 5);
  }

  @Test
  void blocksAnImmediateGapWinBeforeASmallerThreatInALowerColumn() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(3, 'Z');
    board.dropToken(4, 'Z');
    board.dropToken(6, 'Z');

    assertMove(board, 5);
  }

  @Test
  void standardRulesBlockOpponentPairBeforeExtendingOwnPair() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(board, 0);
  }

  @Test
  void blocksAPairEvenWhenTwentyAreRequiredToWin() {
    IConnectBoard board = new ConnectBoardMem(6, 25, 20);
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(24, 'A');
    board.dropToken(24, 'A');
    board.dropToken(24, 'A');

    assertMove(board, 0);
  }

  @Test
  void extendsOwnRunWhenOpposingSinglePiecesStraddleAGap() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(2, 'Z');
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(board, 6);
  }

  @Test
  void usesCenterOnAnEmptyEvenWidthBoard() {
    assertMove(new ConnectBoard(6, 8, 4), 3);
  }

  @Test
  void usesFirstValidWhenCenterIsFullAndNoRunRuleApplies() {
    IConnectBoard board = new ConnectBoard();
    // The two lowest center cells hold Z. A neighboring drop can touch only one Z per direction.
    for (char token : new char[] {'Z', 'Z', 'A', 'A', 'Z', 'A'}) {
      board.dropToken(3, token);
    }

    assertMove(board, 0);
  }
}
