package cpsc2150.connect4.factories;

import cpsc2150.connect4.config.BoardConfig;
import cpsc2150.connect4.config.BoardType;
import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.ConnectBoardMem;
import cpsc2150.connect4.models.IConnectBoard;

/** Creates concrete board implementations from completed {@link BoardConfig} objects. */
public final class BoardFactory {

  /**
   * Creates a stateless board factory.
   *
   * @pre none
   * @post a new BoardFactory is created
   */
  public BoardFactory() {}

  /**
   * Creates the concrete board selected by the supplied configuration.
   *
   * @param config completed board configuration
   * @return the configured board through the {@link IConnectBoard} abstraction
   * @throws IllegalArgumentException if config is null
   * @pre config != null
   * @post if config.getBoardType() == BoardType.ARRAY, returns a new ConnectBoard; if
   *     config.getBoardType() == BoardType.MEMORY, returns a new ConnectBoardMem; the returned board
   *     has config.getRows() rows, config.getColumns() columns, and config.getNumberToWin() as its
   *     win length; config is unchanged
   */
  public IConnectBoard createBoard(BoardConfig config) {
    /*
     * PROJECT 4 GUIDANCE:
     *
     * Apply the Factory pattern here. This class is responsible for selecting and invoking the
     * concrete board constructor. The controller should receive the result as an IConnectBoard.
     * The rotation setting is used by the controller and must not cause this method to rotate the
     * newly created board.
     */
    throw new UnsupportedOperationException("BoardFactory.createBoard is not implemented");
  }
}
