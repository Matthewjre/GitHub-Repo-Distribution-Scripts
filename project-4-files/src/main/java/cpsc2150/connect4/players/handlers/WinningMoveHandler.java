package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Selects an immediate winning move for the AI player when one exists. */
public final class WinningMoveHandler extends AbsMoveHandler {

  /**
   * Creates a winning-move handler with no successor attached.
   *
   * @pre none
   * @post this handler is ready to process requests and has no next handler
   */
  public WinningMoveHandler() {}

  /**
   * Selects the lowest-index column that immediately wins for playerToken.
   *
   * Check the complete winning line through the legal landing cell. A winning drop can join
   * pieces on opposite sides. Undo every trial drop before another trial, delegation, or return.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return the lowest-index immediate winning column, or the result of the next handler
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     playerToken != opponentToken, and at least one column can accept a piece
   * @post if one or more immediate winning moves exist, returns the lowest-index such column;
   *     otherwise delegates; board is unchanged
   */
  @Override
  public int handleMove(IConnectBoard board, char playerToken, char opponentToken) {
    throw new UnsupportedOperationException("WinningMoveHandler.handleMove is not implemented");
  }
}
