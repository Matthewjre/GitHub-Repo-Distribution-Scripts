package cpsc2150.connect4.players;

import static org.junit.jupiter.api.Assertions.assertEquals;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.config.BoardType;
import cpsc2150.connect4.models.BoardDirectionEnum;
import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.ConnectBoardMem;
import cpsc2150.connect4.models.IConnectBoard;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for the complete offensive chain. */
class OffensiveAIPlayerTest {
  private void assertMove(BoardConfig config, IConnectBoard board, int expectedColumn) {
    String before = board.toString();
    IPlayer player = new OffensiveAIPlayer("Computer", 'A', 'Z', config);

    assertEquals(expectedColumn, player.getMove(board));
    assertEquals(before, board.toString());
  }

  @Test
  void takesItsOwnWinBeforeBlockingAnOpponentWinInALowerColumn() {
    IConnectBoard board = new ConnectBoard();
    for (int row = 0; row < 3; row++) {
      board.dropToken(0, 'Z');
      board.dropToken(6, 'A');
    }

    assertMove(new BoardConfig.Builder().build(), board, 6);
  }

  @Test
  void blocksAnImmediateGapWinEvenUnderStandardRules() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(1, 'Z');
    board.dropToken(3, 'Z');
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(new BoardConfig.Builder().build(), board, 2);
  }

  @Test
  void standardRulesExtendOwnPairBeforeBlockingOpponentPair() {
    IConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(new BoardConfig.Builder().build(), board, 6);
  }

  @Test
  void sixToWinAllowsAnOpponentWithThreeToExtendWhileAttacking() {
    BoardConfig config = new BoardConfig.Builder().setNumberToWin(6).build();
    IConnectBoard board = new ConnectBoard(6, 7, 6);
    for (int row = 0; row < 3; row++) {
      board.dropToken(0, 'Z');
    }
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(config, board, 6);
  }

  @Test
  void sixToWinBlocksFourExistingPiecesBeforeTheyBecomeFive() {
    BoardConfig config = new BoardConfig.Builder().setNumberToWin(6).build();
    IConnectBoard board = new ConnectBoard(6, 7, 6);
    for (int row = 0; row < 4; row++) {
      board.dropToken(0, 'Z');
    }
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(config, board, 0);
  }

  @Test
  void twentyToWinBlocksEighteenAtTheLowerOfTwoOpenEnds() {
    BoardConfig config = new BoardConfig.Builder().setColumns(25).setNumberToWin(20).build();
    IConnectBoard board = new ConnectBoard(6, 25, 20);
    for (int col = 1; col <= 18; col++) {
      board.dropToken(col, 'Z');
    }
    board.dropToken(23, 'A');
    board.dropToken(24, 'A');

    assertMove(config, board, 0);
  }

  @Test
  void sixToWinIgnoresANonwinningGapBetweenTwoPairs() {
    BoardConfig config = new BoardConfig.Builder().setNumberToWin(6).build();
    IConnectBoard board = new ConnectBoard(6, 7, 6);
    board.dropToken(0, 'Z');
    board.dropToken(1, 'Z');
    board.dropToken(3, 'Z');
    board.dropToken(4, 'Z');
    board.dropToken(6, 'A');
    board.dropToken(6, 'A');

    assertMove(config, board, 6);
  }

  @Test
  void rotatingAStandardMemoryBoardPreservesItsOriginalBlockingPolicy() {
    BoardConfig config =
        new BoardConfig.Builder().setBoardType(BoardType.MEMORY).setRotationEnabled(true).build();
    IPlayer player = new OffensiveAIPlayer("Computer", 'A', 'Z', config);
    IConnectBoard board = new ConnectBoardMem();
    board.rotateBoard(BoardDirectionEnum.NINETY_DEGREES);
    board.dropToken(0, 'Z');
    board.dropToken(0, 'Z');
    board.dropToken(5, 'A');
    board.dropToken(5, 'A');
    String before = board.toString();

    assertEquals(5, player.getMove(board));
    assertEquals(before, board.toString());
  }

  @Test
  void opensInTheCenterWhenThereAreNoRuns() {
    assertMove(new BoardConfig.Builder().build(), new ConnectBoard(), 3);
  }
}
