package cpsc2150.connect4.models;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * A memory-backed implementation of {@link IConnectBoard} that stores only occupied positions.
 * Each non-empty piece is a key in a {@link HashMap}, and that key's value contains every board
 * position occupied by that piece.
 */
public class ConnectBoardMem extends AbsConnectBoard {
  private HashMap<Character, ArrayList<BoardPosition>> board;

  /*
   * PROJECT 4 GUIDANCE:
   *
   * The field above is the required board representation. Empty positions must not be stored.
   * Every occupied BoardPosition must appear exactly once, under the piece that occupies it. A
   * BoardPosition must never appear in more than one list or appear more than once in the same
   * list. Do not add a two-dimensional array or another field that independently stores the entire
   * board. You may add private helper methods and temporary local data structures.
   */

  /**
   * Creates an empty memory-backed board using the standard Connect4 defaults.
   *
   * @pre none
   * @post getNumRows() == DEFAULT_ROWS, getNumColumns() == DEFAULT_COLS, getNumToWin() ==
   *     DEFAULT_WIN_LENGTH, and every board position contains EMPTY
   */
  public ConnectBoardMem() {
    super(DEFAULT_ROWS, DEFAULT_COLS, DEFAULT_WIN_LENGTH);
    throw new UnsupportedOperationException("ConnectBoardMem is not implemented");
  }

  /**
   * Creates an empty memory-backed board with the requested dimensions and win length.
   *
   * @param rows number of rows in the board
   * @param cols number of columns in the board
   * @param numToWin number of consecutive pieces required to win
   * @throws IllegalArgumentException if rows, cols, or numToWin are not positive, or if numToWin
   *     exceeds both dimensions
   * @pre none
   * @post getNumRows() == rows, getNumColumns() == cols, getNumToWin() == numToWin, and every board
   *     position contains EMPTY
   */
  public ConnectBoardMem(int rows, int cols, int numToWin) {
    super(rows, cols, numToWin);
    throw new UnsupportedOperationException("ConnectBoardMem is not implemented");
  }

  /**
   * Gets the piece stored at a requested board position.
   *
   * @param pos position to inspect
   * @return the piece stored at pos, or EMPTY when pos is unoccupied
   * @pre {@code pos != null}, {@code 0 <= pos.row() && pos.row() < getNumRows()}, and {@code 0
   *     <= pos.col() && pos.col() < getNumColumns()}
   * @post returns the piece associated with pos when pos is stored; otherwise returns EMPTY; the
   *     board is unchanged
   */
  @Override
  public char whatsAtPos(BoardPosition pos) {
    throw new UnsupportedOperationException("ConnectBoardMem.whatsAtPos is not implemented");
  }

  /**
   * Replaces or clears the contents of one board position.
   *
   * @param pos position to change
   * @param token new piece, or EMPTY to clear the position
   * @pre {@code pos != null}, {@code 0 <= pos.row() && pos.row() < getNumRows()}, and {@code 0
   *     <= pos.col() && pos.col() < getNumColumns()}
   * @post whatsAtPos(pos) == token; pos does not remain associated with any previous piece; if token
   *     == EMPTY, pos is not stored in any list; every other board position is unchanged
   */
  @Override
  public void setPosition(BoardPosition pos, char token) {
    throw new UnsupportedOperationException("ConnectBoardMem.setPosition is not implemented");
  }

  /**
   * Rotates the current board and reapplies gravity.
   *
   * @param dir number of clockwise quarter-turns to apply to the current board
   * @pre dir != null
   * @post the current board is rotated according to dir; tokens settle into the lowest available
   *     positions in their resulting columns; token counts and pieces are preserved; dimensions are
   *     exchanged after NINETY_DEGREES or TWO_HUNDRED_SEVENTY_DEGREES
   */
  @Override
  public void rotateBoard(BoardDirectionEnum dir) {
    throw new UnsupportedOperationException("ConnectBoardMem.rotateBoard is not implemented");
  }
}
