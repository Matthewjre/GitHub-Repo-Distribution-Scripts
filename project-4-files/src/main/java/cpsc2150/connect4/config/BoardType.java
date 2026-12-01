package cpsc2150.connect4.config;

/** Identifies the concrete board implementation selected for a Connect4 game. */
public enum BoardType {
  /** Selects the dense, two-dimensional-array implementation. */
  ARRAY,

  /** Selects the memory-backed map implementation. */
  MEMORY
}
