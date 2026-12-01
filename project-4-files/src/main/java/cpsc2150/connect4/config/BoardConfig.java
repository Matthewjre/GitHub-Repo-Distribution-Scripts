package cpsc2150.connect4.config;

import cpsc2150.connect4.models.IConnectBoard;

/**
 * Stores the completed configuration used to create and operate a Connect4 board.
 *
 * <p>A {@code BoardConfig} is immutable after construction. Instances must be created through the
 * nested {@link Builder}.
 */
public final class BoardConfig {
  /** Largest row count accepted during game setup. */
  public static final int MAX_ROWS = 100;

  /** Largest column count accepted during game setup. */
  public static final int MAX_COLS = 100;

  /** Largest win length accepted during game setup. */
  public static final int MAX_WIN_LENGTH = 25;

  /** Starting row count. */
  private final int rows;

  /** Starting column count. */
  private final int columns;

  /** Consecutive pieces needed for a win. */
  private final int numberToWin;

  /** Selected storage implementation. */
  private final BoardType boardType;

  /** Whether the controller schedules clockwise rotations. */
  private final boolean rotationEnabled;

  /**
   * Creates an immutable board configuration.
   *
   * @param rows configured number of rows
   * @param columns configured number of columns
   * @param numberToWin configured number of consecutive pieces required to win
   * @param boardType configured concrete board implementation
   * @param rotationEnabled whether clockwise board rotation is enabled
   * @pre the dimensions and win length are positive and within the game setup limits, the win
   *     length fits in at least one dimension, and boardType != null
   * @post getRows() == rows, getColumns() == columns, getNumberToWin() == numberToWin,
   *     getBoardType() == boardType, and isRotationEnabled() == rotationEnabled
   */
  private BoardConfig(
      int rows,
      int columns,
      int numberToWin,
      BoardType boardType,
      boolean rotationEnabled) {
    this.rows = rows;
    this.columns = columns;
    this.numberToWin = numberToWin;
    this.boardType = boardType;
    this.rotationEnabled = rotationEnabled;
  }

  /**
   * Gets the configured number of rows.
   *
   * @return configured row count
   * @pre none
   * @post returns the row count stored in this immutable configuration
   */
  public int getRows() {
    return rows;
  }

  /**
   * Gets the configured number of columns.
   *
   * @return configured column count
   * @pre none
   * @post returns the column count stored in this immutable configuration
   */
  public int getColumns() {
    return columns;
  }

  /**
   * Gets the configured number of consecutive pieces required to win.
   *
   * @return configured win length
   * @pre none
   * @post returns the win length stored in this immutable configuration
   */
  public int getNumberToWin() {
    return numberToWin;
  }

  /**
   * Gets the selected concrete board implementation.
   *
   * @return configured board type
   * @pre none
   * @post returns the board type stored in this immutable configuration
   */
  public BoardType getBoardType() {
    return boardType;
  }

  /**
   * Gets whether clockwise board rotation is enabled.
   *
   * @return true when clockwise rotation is enabled; false otherwise
   * @pre none
   * @post returns the rotation setting stored in this immutable configuration
   */
  public boolean isRotationEnabled() {
    return rotationEnabled;
  }

  /**
   * Identifies standard rules from the starting dimensions and win length.
   *
   * @return true for the standard six-row, seven-column, four-to-win configuration
   * @pre none
   * @post the result depends only on the original rows, columns, and win length
   */
  public boolean isStandardRules() {
    return rows == IConnectBoard.DEFAULT_ROWS
        && columns == IConnectBoard.DEFAULT_COLS
        && numberToWin == IConnectBoard.DEFAULT_WIN_LENGTH;
  }

  /**
   * Builds immutable {@link BoardConfig} instances from a valid default configuration and optional
   * overrides.
   *
   * <p>A new builder must begin with the default board dimensions and win length from {@link
   * IConnectBoard}, use {@link BoardType#ARRAY}, and have rotation disabled. The required fluent
   * methods are {@code setRows}, {@code setColumns}, {@code setNumberToWin}, {@code setBoardType},
   * {@code setRotationEnabled}, and {@code build}.
   */
  public static final class Builder {
    /** Proposed starting row count. */
    private int rows = IConnectBoard.DEFAULT_ROWS;

    /** Proposed starting column count. */
    private int columns = IConnectBoard.DEFAULT_COLS;

    /** Proposed number of consecutive pieces needed for a win. */
    private int numberToWin = IConnectBoard.DEFAULT_WIN_LENGTH;

    /** Proposed board implementation. */
    private BoardType boardType = BoardType.ARRAY;

    /** Whether to enable clockwise board rotation. */
    private boolean rotationEnabled;

    /**
     * Starts a builder with the board defaults, array storage, and rotation disabled.
     *
     * @pre none
     * @post the five settings have the defaults documented on this class
     */
    public Builder() {}

    /**
     * Sets the proposed row count.
     *
     * @param rows requested row count
     * @return this builder
     * @pre none
     * @post the builder stores the supplied row count and preserves the other settings
     */
    public Builder setRows(int rows) {
      this.rows = rows;
      return this;
    }

    /**
     * Sets the proposed column count.
     *
     * @param columns requested column count
     * @return this builder
     * @pre none
     * @post the builder stores the supplied column count and preserves the other settings
     */
    public Builder setColumns(int columns) {
      this.columns = columns;
      return this;
    }

    /**
     * Sets the proposed win length.
     *
     * @param numberToWin requested win length
     * @return this builder
     * @pre none
     * @post the builder stores the supplied win length and preserves the other settings
     */
    public Builder setNumberToWin(int numberToWin) {
      this.numberToWin = numberToWin;
      return this;
    }

    /**
     * Sets the proposed board implementation.
     *
     * @param boardType requested board implementation
     * @return this builder
     * @pre none
     * @post the builder stores the supplied board implementation and preserves the other settings
     */
    public Builder setBoardType(BoardType boardType) {
      this.boardType = boardType;
      return this;
    }

    /**
     * Sets the proposed rotation setting.
     *
     * @param rotationEnabled requested rotation setting
     * @return this builder
     * @pre none
     * @post the builder stores the supplied rotation setting and preserves the other settings
     */
    public Builder setRotationEnabled(boolean rotationEnabled) {
      this.rotationEnabled = rotationEnabled;
      return this;
    }

    /**
     * Builds a new immutable configuration from the current settings.
     *
     * @return a new configuration containing a snapshot of the five current settings
     * @throws IllegalStateException if any dimension or the win length is outside the game
     *     setup limits, the win length exceeds both dimensions, or the board type is null
     * @pre none
     * @post every successful call returns a new BoardConfig independent of later builder changes
     */
    public BoardConfig build() {
      if (rows < 1
          || rows > MAX_ROWS
          || columns < 1
          || columns > MAX_COLS
          || numberToWin < 1
          || numberToWin > MAX_WIN_LENGTH
          || numberToWin > Math.max(rows, columns)
          || boardType == null) {
        throw new IllegalStateException("Invalid board configuration");
      }

      return new BoardConfig(rows, columns, numberToWin, boardType, rotationEnabled);
    }
  }
}
