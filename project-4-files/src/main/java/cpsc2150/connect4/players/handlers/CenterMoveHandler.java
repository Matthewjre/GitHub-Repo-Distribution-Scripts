package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Selects a playable center column when no higher-priority rule has selected a move. */
public final class CenterMoveHandler extends AbsMoveHandler {

  /**
   * Creates a center-move handler with no successor attached.
   *
   * @pre none
   * @post this handler is ready to process requests and has no next handler
   */
  public CenterMoveHandler() {}

  /**
   * Selects a valid center column using the required deterministic tie-breaking rule.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return a valid center column, or the result of the next handler
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     playerToken != opponentToken, and at least one column can accept a piece
   * @post for an odd number of columns, returns the middle column when it is valid; for an even
   *     number of columns, tries the lower-index center and then the higher-index center; delegates
   *     when no applicable center column is valid; board is unchanged
   */
  @Override
  public int handleMove(IConnectBoard board, char playerToken, char opponentToken) {
    throw new UnsupportedOperationException("CenterMoveHandler.handleMove is not implemented");
  }
}
