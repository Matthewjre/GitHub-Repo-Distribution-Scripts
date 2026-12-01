package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Stores the successor shared by concrete move handlers and provides common delegation behavior. */
public abstract class AbsMoveHandler implements IMoveHandler {
  /** Receives the request when this handler cannot choose a move. */
  private IMoveHandler next;

  /**
   * Creates a handler with no successor attached.
   *
   * @pre none
   * @post this handler has no next handler
   */
  protected AbsMoveHandler() {}

  /**
   * Sets the next handler in this chain.
   *
   * @param next next handler, or null to remove the successor
   * @pre none
   * @post this handler delegates future unhandled requests to next
   */
  @Override
  public void setNext(IMoveHandler next) {
    /*
     * PROJECT 4 GUIDANCE:
     *
     * Store the supplied successor so concrete handlers can share one consistent chaining
     * mechanism. Do not perform move-selection work in this method.
     */
    throw new UnsupportedOperationException("AbsMoveHandler.setNext is not implemented");
  }

  /**
   * Passes an unhandled move request to this handler's successor.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return the move selected by the next handler
   * @throws IllegalStateException if no successor is attached
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     and playerToken != opponentToken
   * @post if a successor exists, returns that successor's result; otherwise throws; board is
   *     unchanged unless a successor violates its own contract
   */
  protected int passToNext(IConnectBoard board, char playerToken, char opponentToken) {
    /*
     * PROJECT 4 GUIDANCE:
     *
     * This helper is the common delegation step used by concrete handlers when their rule does not
     * apply. It should not choose a move itself.
     */
    throw new UnsupportedOperationException("AbsMoveHandler.passToNext is not implemented");
  }
}
