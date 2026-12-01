package cpsc2150.connect4.players;

/** Identifies the concrete move-selection strategy used by a Connect4 player. */
public enum PlayerType {
  /** Reads moves from a human user. */
  HUMAN,

  /** Chooses randomly among valid columns. */
  RANDOM,

  /** Extends its own runs after addressing the threats specified by the starting rules. */
  OFFENSIVE,

  /** Blocks an opponent's playable extension of two or more pieces before extending its own run. */
  DEFENSIVE
}
