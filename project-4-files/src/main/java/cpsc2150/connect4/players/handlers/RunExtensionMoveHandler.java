package cpsc2150.connect4.players.handlers;

import cpsc2150.connect4.models.IConnectBoard;

/**
 * Looks for a legal drop that extends an existing, uninterrupted run of a specified token.
 * An AI uses its own token to attack and the opponent's token to block that same opportunity.
 */
public final class RunExtensionMoveHandler extends AbsMoveHandler {
  /** Piece whose run this instance is looking to extend or block. */
  private final char runToken;

  /** Smallest one-sided count that qualifies, excluding the landing cell. */
  private final int minimumExistingRun;

  /**
   * Creates a rule for extending or blocking runs of one piece type.
   *
   * @param runToken piece whose existing runs this handler evaluates
   * @param minimumExistingRun minimum number of adjacent pieces already on the board
   * @pre runToken != IConnectBoard.EMPTY and minimumExistingRun >= 1
   * @post this handler uses the supplied token and threshold and has no successor
   */
  public RunExtensionMoveHandler(char runToken, int minimumExistingRun) {
    this.runToken = runToken;
    this.minimumExistingRun = minimumExistingRun;
  }

  /**
   * Scores each playable column at the row where a dropped token would land. Start at a neighbor
   * of the landing cell and count consecutive runToken pieces moving away in one direction.
   * Stop at a different piece, an empty cell, or the board edge. Consider both directions along
   * each horizontal, vertical, and diagonal line. The column's score is the largest single
   * count. The landing cell is excluded. Never add counts from opposite sides. For example, a
   * playable gap in {@code XX_XX} scores two for X.
   *
   * @param board current board state
   * @param playerToken piece used by the AI player
   * @param opponentToken piece used by the opponent
   * @return the lowest-index column with the greatest qualifying score, or the successor's result
   * @pre board != null, playerToken and opponentToken are distinct non-empty pieces, runToken is
   *     one of those pieces, and at least one column can accept a piece
   * @post if any score reaches minimumExistingRun, returns the best qualifying column; otherwise
   *     delegates the original request. The board is unchanged before delegation and on return.
   */
  @Override
  public int handleMove(IConnectBoard board, char playerToken, char opponentToken) {
    throw new UnsupportedOperationException("RunExtensionMoveHandler.handleMove is not implemented");
  }
}
