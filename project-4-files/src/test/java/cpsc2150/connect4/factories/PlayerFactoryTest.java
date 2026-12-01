package cpsc2150.connect4.factories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import cpsc2150.connect4.players.DefensiveAIPlayer;
import cpsc2150.connect4.players.HumanPlayer;
import cpsc2150.connect4.players.IPlayer;
import cpsc2150.connect4.players.OffensiveAIPlayer;
import cpsc2150.connect4.players.PlayerType;
import cpsc2150.connect4.players.RandomAIPlayer;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/** Instructor-provided tests for {@link PlayerFactory}. */
class PlayerFactoryTest {
  private final PlayerFactory factory = new PlayerFactory();

  @Test
  void createsHumanAndNormalizesPieceWithoutReadingInput() {
    BoardConfig config = new BoardConfig.Builder().build();
    try (Scanner input = new Scanner("4")) {
      IPlayer player = factory.createPlayer(PlayerType.HUMAN, "Player 1", 'a', 'z', input, config);

      assertInstanceOf(HumanPlayer.class, player);
      assertEquals("Player 1", player.getName());
      assertEquals('A', player.getToken());
      assertEquals(4, input.nextInt());
    }
  }

  @Test
  void createsRandomAi() {
    BoardConfig config = new BoardConfig.Builder().build();
    IPlayer player = factory.createPlayer(PlayerType.RANDOM, "Computer", 'a', 'z', null, config);

    RandomAIPlayer ai = assertInstanceOf(RandomAIPlayer.class, player);
    assertEquals('A', ai.getToken());
    assertEquals('Z', ai.getOpponentToken());
  }

  @Test
  void createsOffensiveAiUsingTheStartingDimensions() {
    BoardConfig config = new BoardConfig.Builder().setColumns(8).build();
    IPlayer player = factory.createPlayer(PlayerType.OFFENSIVE, "Offense", 'q', 'r', null, config);
    OffensiveAIPlayer ai = assertInstanceOf(OffensiveAIPlayer.class, player);
    assertEquals("Offense", ai.getName());
    assertEquals('Q', ai.getToken());
    assertEquals('R', ai.getOpponentToken());

    // Four to win on 6 x 8 is expanded. An opponent pair outranks extending Q's own pair.
    IConnectBoard board = new ConnectBoard(6, 8, 4);
    board.dropToken(0, 'R');
    board.dropToken(0, 'R');
    board.dropToken(7, 'Q');
    board.dropToken(7, 'Q');
    assertEquals(0, ai.getMove(board));
  }

  @Test
  void createsDefensiveAi() {
    BoardConfig config = new BoardConfig.Builder().build();
    IPlayer player = factory.createPlayer(PlayerType.DEFENSIVE, "Defense", 'm', 'p', null, config);

    DefensiveAIPlayer ai = assertInstanceOf(DefensiveAIPlayer.class, player);
    assertEquals("Defense", ai.getName());
    assertEquals('M', ai.getToken());
    assertEquals('P', ai.getOpponentToken());
  }

  @Test
  void rejectsNonAlphabeticPiece() {
    BoardConfig config = new BoardConfig.Builder().build();
    assertThrows(
        IllegalArgumentException.class,
        () -> factory.createPlayer(PlayerType.RANDOM, "Computer", '1', 'Z', null, config));
  }

  @Test
  void rejectsDuplicatePiecesIgnoringCase() {
    BoardConfig config = new BoardConfig.Builder().build();
    assertThrows(
        IllegalArgumentException.class,
        () -> factory.createPlayer(PlayerType.DEFENSIVE, "Computer", 'a', 'A', null, config));
  }

  @Test
  void requiresScannerForHuman() {
    BoardConfig config = new BoardConfig.Builder().build();
    assertThrows(
        IllegalArgumentException.class,
        () -> factory.createPlayer(PlayerType.HUMAN, "Player 1", 'A', 'Z', null, config));
  }

  @Test
  void requiresStartingConfig() {
    assertThrows(
        IllegalArgumentException.class,
        () -> factory.createPlayer(PlayerType.OFFENSIVE, "Offense", 'A', 'Z', null, null));
  }
}
