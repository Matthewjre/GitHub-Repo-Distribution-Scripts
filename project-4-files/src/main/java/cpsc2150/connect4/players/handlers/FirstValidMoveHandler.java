package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Provides the deterministic final fallback for an AI player's move-selection chain. */
public final class FirstValidMoveHandler extends AbsMoveHandler {

  /**
   * Creates a first-valid-move handler with no successor attached.
   *
   * @pre none
   * @post this handler is ready to process requests and has no next handler
   */
  public FirstValidMoveHandler() {}

  /**
   * Selects the lowest-index column that can accept a piece.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return the lowest-index valid column
   * @throws IllegalStateException if no column can accept a piece
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     and playerToken != opponentToken
   * @post when a valid column exists, returns the lowest-index valid column; otherwise throws;
   *     board is unchanged
   */
  @Override
  public int handleMove(IConnectBoard board, char playerToken, char opponentToken) {
    throw new UnsupportedOperationException("FirstValidMoveHandler.handleMove is not implemented");
  }
}
