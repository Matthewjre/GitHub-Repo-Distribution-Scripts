package cpsc2150.connect4.factories;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.players.DefensiveAIPlayer;
import cpsc2150.connect4.players.HumanPlayer;
import cpsc2150.connect4.players.IPlayer;
import cpsc2150.connect4.players.OffensiveAIPlayer;
import cpsc2150.connect4.players.PlayerType;
import cpsc2150.connect4.players.RandomAIPlayer;
import java.util.Scanner;

/** Creates concrete player strategies through the {@link IPlayer} abstraction. */
public final class PlayerFactory {

  /**
   * Creates a stateless player factory.
   *
   * @pre none
   * @post a new PlayerFactory is created
   */
  public PlayerFactory() {}

  /**
   * Creates a player of the requested type.
   *
   * @param type concrete player strategy to create
   * @param name display name for the player
   * @param token piece selected by this player
   * @param opponentToken piece selected by the opposing player
   * @param input scanner used by a human player; may be null for an AI player
   * @param config completed starting configuration shared with BoardFactory
   * @return a newly created player through the {@link IPlayer} abstraction
   * @throws IllegalArgumentException if type or config is null, name is null or blank, either piece
   *     is not alphabetic, the pieces are equal ignoring case, or type is HUMAN and input is null
   * @pre type and config are non-null, name is non-blank, both pieces are letters that differ
   *     after conversion to uppercase, and input is non-null for a human player
   * @post returns a {@link HumanPlayer} for HUMAN, a {@link RandomAIPlayer} for RANDOM, an
   *     {@link OffensiveAIPlayer} for OFFENSIVE, or a {@link DefensiveAIPlayer} for DEFENSIVE.
   *     The player keeps the supplied name. Pieces are normalized with Character.toUpperCase.
   *     The offensive player uses config to choose its blocking threshold. Input is not consumed.
   */
  public IPlayer createPlayer(
      PlayerType type,
      String name,
      char token,
      char opponentToken,
      Scanner input,
      BoardConfig config) {
    /*
     * PROJECT 4 GUIDANCE:
     *
     * Apply the Factory pattern here. Validate the supplied player information, normalize both
     * pieces to uppercase, select the requested concrete class, and return it as an IPlayer. This
     * method must not prompt the user or contain game-loop logic.
     */
    throw new UnsupportedOperationException("PlayerFactory.createPlayer is not implemented");
  }
}
