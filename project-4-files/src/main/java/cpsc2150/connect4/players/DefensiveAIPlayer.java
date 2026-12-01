package cpsc2150.connect4.players;

import cpsc2150.connect4.models.IConnectBoard;
import cpsc2150.connect4.players.handlers.BlockingMoveHandler;
import cpsc2150.connect4.players.handlers.CenterMoveHandler;
import cpsc2150.connect4.players.handlers.FirstValidMoveHandler;
import cpsc2150.connect4.players.handlers.IMoveHandler;
import cpsc2150.connect4.players.handlers.RunExtensionMoveHandler;
import cpsc2150.connect4.players.handlers.WinningMoveHandler;

/** Takes a win, blocks immediate losses and two-piece or longer runs, then extends its own run. */
public final class DefensiveAIPlayer extends AbsAIPlayer {
  /** Entry point for each move request, linked once when this player is created. */
  private final IMoveHandler firstHandler;

  /**
   * Creates an AI player with its complete handler chain.
   *
   * @param name display name
   * @param token this player's piece
   * @param opponentToken the opponent's piece
   * @pre name != null, the pieces are distinct and non-empty
   * @post the player retains the supplied name and pieces and has a complete move-handler chain
   */
  public DefensiveAIPlayer(String name, char token, char opponentToken) {
    super(name, token, opponentToken);
    firstHandler = buildChain();
  }

  /**
   * Builds the chain with the two-piece opponent rule ahead of the AI's own extension rule.
   *
   * @return the first handler of the complete chain
   * @pre none
   * @post the winning handler heads an ordered chain ending with the first-valid fallback
   */
  private IMoveHandler buildChain() {
    IMoveHandler win = new WinningMoveHandler();
    IMoveHandler blockWin = new BlockingMoveHandler();
    IMoveHandler blockRun = new RunExtensionMoveHandler(getOpponentToken(), 2);
    IMoveHandler attack = new RunExtensionMoveHandler(getToken(), 1);
    IMoveHandler center = new CenterMoveHandler();

    win.setNext(blockWin);
    blockWin.setNext(blockRun);
    blockRun.setNext(attack);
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
