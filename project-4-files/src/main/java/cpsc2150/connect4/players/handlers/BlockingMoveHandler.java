package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Selects a move that blocks an immediate opponent win when one exists. */
public final class BlockingMoveHandler extends AbsMoveHandler {

  /**
   * Creates a blocking-move handler with no successor attached.
   *
   * @pre none
   * @post this handler is ready to process requests and has no next handler
   */
  public BlockingMoveHandler() {}

  /**
   * Selects the lowest-index column in which opponentToken could win immediately.
   *
   * Evaluate the opponent's trial drop with the board's full win check. A winning drop can join
   * pieces on opposite sides. Undo every trial drop before another trial, delegation, or return.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return the lowest-index immediate blocking column, or the result of the next handler
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     playerToken != opponentToken, and at least one column can accept a piece
   * @post if one or more immediate opponent wins exist, returns the lowest-index column that blocks
   *     one; otherwise delegates; board is unchanged
   */
  @Override
  public int handleMove(IConnectBoard board, char playerToken, char opponentToken) {
    throw new UnsupportedOperationException("BlockingMoveHandler.handleMove is not implemented");
  }
}
