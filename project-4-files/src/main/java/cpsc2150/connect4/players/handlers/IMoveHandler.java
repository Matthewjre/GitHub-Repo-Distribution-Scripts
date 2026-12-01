package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/** Defines one handler in an AI player's ordered move-selection chain. */
public interface IMoveHandler {

  /**
   * Sets the next handler that should receive a request when this handler cannot select a move.
   *
   * @param next next handler in the chain; null indicates that no successor is attached
   * @pre none
   * @post this handler's successor is next
   */
  void setNext(IMoveHandler next);

  /**
   * Selects a move or delegates the request to the next handler.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return a valid column selected by this handler or a later handler in the chain
   * @throws IllegalStateException if this handler cannot select a move and no later handler can
   *     process the request
   * @pre board != null, playerToken != IConnectBoard.EMPTY, opponentToken != IConnectBoard.EMPTY,
   *     playerToken != opponentToken, and at least one column can accept a piece
   * @post returns a column c for which board.canDropInColumn(c) is true, and board is unchanged
   */
  int handleMove(IConnectBoard board, char playerToken, char opponentToken);
}
