package cpsc2150.connect4.players;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.models.IConnectBoard;
import cpsc2150.connect4.players.handlers.BlockingMoveHandler;
import cpsc2150.connect4.players.handlers.CenterMoveHandler;
import cpsc2150.connect4.players.handlers.FirstValidMoveHandler;
import cpsc2150.connect4.players.handlers.IMoveHandler;
import cpsc2150.connect4.players.handlers.RunExtensionMoveHandler;
import cpsc2150.connect4.players.handlers.WinningMoveHandler;

/** Takes a win, addresses threats under the starting rules, then extends its longest playable run. */
public final class OffensiveAIPlayer extends AbsAIPlayer {
  /** Entry point for each move request, linked once when this player is created. */
  private final IMoveHandler firstHandler;

  /**
   * Creates an AI player with its complete handler chain.
   *
   * @param name display name
   * @param token this player's piece
   * @param opponentToken the opponent's piece
   * @param config starting board configuration
   * @pre name != null, the pieces are distinct and non-empty, and config != null
   * @post the player retains the supplied name and pieces and has a complete move-handler chain
   */
  public OffensiveAIPlayer(String name, char token, char opponentToken, BoardConfig config) {
    super(name, token, opponentToken);
    firstHandler = buildChain(config);
  }

  /**
   * Builds the chain once using the starting rules, so rotation cannot change its priorities.
   *
   * @param config starting board configuration
   * @return the first handler of the complete chain
   * @pre config != null
   * @post the winning handler heads an ordered chain ending with the first-valid fallback
   */
  private IMoveHandler buildChain(BoardConfig config) {
    IMoveHandler win = new WinningMoveHandler();
    IMoveHandler blockWin = new BlockingMoveHandler();
    IMoveHandler attack = new RunExtensionMoveHandler(getToken(), 1);
    IMoveHandler center = new CenterMoveHandler();

    win.setNext(blockWin);
    if (config.isStandardRules()) {
      blockWin.setNext(attack);
    } else {
      int minimumRun = Math.max(1, config.getNumberToWin() - 2);
      IMoveHandler blockRun = new RunExtensionMoveHandler(getOpponentToken(), minimumRun);
      blockWin.setNext(blockRun);
      blockRun.setNext(attack);
    }
    attack.setNext(center);
    center.setNext(new FirstValidMoveHandler());
    return win;
  }

  /**
   * Requests a move from the head of this player's chain.
   *
   * @param board current board state
   * @return the column selected by the first applicable handler
   * @pre board != null and at least one column can accept a piece
   * @post the selected column can accept a piece and the board is unchanged
   */
  @Override
  public int getMove(IConnectBoard board) {
    return firstHandler.handleMove(board, getToken(), getOpponentToken());
  }
}
