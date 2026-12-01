package cpsc2150.connect4.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cpsc2150.connect4.views.Connect4App;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Console integration tests for the controller. Each test scripts a full session's input through a
 * redirected System.in, runs one game, and checks the captured terminal output against the Project
 * 4 console message guide. The scripted moves cycle through the columns so the game always reaches
 * a win or a tie no matter which side is selected to move first.
 */
class GameControllerTest {
  private final InputStream originalIn = System.in;
  private final PrintStream originalOut = System.out;

  @AfterEach
  void restoreStreams() {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  /**
   * Runs one complete game session with the given input script and returns the printed output.
   *
   * @param input every line the user types during the session
   * @return the text printed to the terminal during the session
   */
  private String runGame(String input) {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    new GameController(new Connect4App()).playGame();
    return out.toString();
  }

  /**
   * Builds a move script that cycles through the playable columns.
   *
   * @param columns number of columns on the board
   * @param cycles number of full passes through the columns
   * @return one column number per line, cycling from 0 to columns - 1
   */
  private String cycleColumns(int columns, int cycles) {
    StringBuilder moves = new StringBuilder();
    for (int i = 0; i < cycles; i++) {
      for (int c = 0; c < columns; c++) {
        moves.append(c).append(System.lineSeparator());
      }
    }
    return moves.toString();
  }

  /**
   * Builds a move script that repeats one column choice.
   *
   * @param column column chosen on every turn
   * @param turns number of choices to script
   * @return one column number per line
   */
  private String repeatColumn(int column, int turns) {
    StringBuilder moves = new StringBuilder();
    for (int i = 0; i < turns; i++) {
      moves.append(column).append(System.lineSeparator());
    }
    return moves.toString();
  }

  @Test
  void decliningToStartExitsSetupBeforeTheBoardPrompt() {
    String out = runGame("n" + System.lineSeparator());

    assertTrue(out.contains("Welcome to Connect4!"));
    assertTrue(out.contains("Start a new game? [y/n]: "));
    assertFalse(out.contains("Choose a board"));
  }

  @Test
  void standardHumanGameUsesCustomPiecesWithoutExpandedPrompts() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "q"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertFalse(out.contains("Enter the number of rows"));
    assertTrue(out.contains("Player 1, choose your piece: "));
    assertTrue(out.contains("Player 2, choose your piece: "));
    assertTrue(out.contains("Player 1 (X), enter a column: "));
    assertTrue(out.contains("Player 2 (Q), enter a column: "));
    assertTrue(endedWithResult(out));
    // The starting board is displayed before the first player is announced.
    assertTrue(
        out.indexOf("|0|1|2|3|4|5|6|" + System.lineSeparator()) < out.indexOf(" goes first."));
  }

  @Test
  void duplicatePieceInADifferentCaseRepeatsTheSecondPiecePrompt() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "X"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertEquals(
        1, countOccurrences(out, "That piece is already in use. Choose a different letter."));
    assertEquals(2, countOccurrences(out, "Player 2, choose your piece: "));
    assertTrue(out.contains("Player 2 (O), enter a column: "));
    assertTrue(endedWithResult(out));
  }

  @Test
  void nonLetterAndMultiCharacterPiecesAreRejected() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "ab"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertEquals(2, countOccurrences(out, "Please enter one alphabetic character."));
    assertTrue(endedWithResult(out));
  }

  @Test
  void blankSetupResponsesAreRejected() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertEquals(1, countOccurrences(out, "Please enter a non-empty response."));
    assertTrue(endedWithResult(out));
  }

  @Test
  void invalidYesNoAndSetupNumbersRepeatTheirPrompts() {
    String input =
        "maybe"
            + System.lineSeparator()
            + "y"
            + System.lineSeparator()
            + "0"
            + System.lineSeparator()
            + "5"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertEquals(1, countOccurrences(out, "Please answer yes or no."));
    assertEquals(2, countOccurrences(out, "Please enter a whole number between 1 and 2."));
    assertTrue(endedWithResult(out));
  }

  @Test
  void expandedMemoryBoardPromptsForDimensionsAndCapsTheWinLength() {
    String input =
        "y"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "3"
            + System.lineSeparator()
            + "8"
            + System.lineSeparator()
            + "9"
            + System.lineSeparator()
            + "8"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(8, 20);
    String out = runGame(input);

    assertTrue(out.contains("Enter the number of rows (1 to 100): "));
    assertTrue(out.contains("Enter the number of columns (1 to 100): "));
    assertEquals(2, countOccurrences(out, "Enter the number of pieces in a row to win (1 to 8): "));
    assertEquals(1, countOccurrences(out, "Please enter a whole number between 1 and 8."));
    assertTrue(out.contains("|0|1|2|3|4|5|6|7|" + System.lineSeparator()));
    assertTrue(out.contains("The game is a tie."));
  }

  @Test
  void expandedDimensionsAboveTwentyFiveCapTheWinLengthAtTwentyFive() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "30"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "26"
            + System.lineSeparator()
            + "25"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + repeatColumn(0, 35);
    String out = runGame(input);

    assertEquals(
        2, countOccurrences(out, "Enter the number of pieces in a row to win (1 to 25): "));
    assertEquals(1, countOccurrences(out, "Please enter a whole number between 1 and 25."));
    assertTrue(out.contains("The game is a tie."));
  }

  @Test
  void humanMovesRejectBadTextOutOfRangeAndFullColumns() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + repeatColumn(0, 7)
            + "abc"
            + System.lineSeparator()
            + "9"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertEquals(1, countOccurrences(out, "Invalid input. Please enter a column number."));
    assertTrue(countOccurrences(out, "That column is not valid or is full. Try again.") >= 2);
    assertTrue(endedWithResult(out));
  }

  @Test
  void gameAgainstTheRandomAiReportsEachComputerMove() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 30);
    String out = runGame(input);

    assertTrue(out.contains("Choose the computer's piece: "));
    assertTrue(Pattern.compile("Computer \\(O\\), enter a column: \\d+").matcher(out).find());
    assertTrue(endedWithResult(out));
  }

  @Test
  void gameAgainstTheOffensiveAiReportsEachComputerMove() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "3"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 30);
    String out = runGame(input);

    assertTrue(Pattern.compile("Computer \\(O\\), enter a column: \\d+").matcher(out).find());
    assertTrue(endedWithResult(out));
  }

  @Test
  void gameAgainstTheDefensiveAiReportsEachComputerMove() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "4"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 30);
    String out = runGame(input);

    assertTrue(Pattern.compile("Computer \\(O\\), enter a column: \\d+").matcher(out).find());
    assertTrue(endedWithResult(out));
  }

  @Test
  void rotationOnARectangularBoardTurnsTheCurrentBoardAndSwapsDimensions() {
    // Two rows by eight columns with eight to win cannot produce a winning line before the
    // board fills on turn 16, so the 3-to-5 turn schedule always triggers at least two
    // quarter-turns before the tie.
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "2"
            + System.lineSeparator()
            + "8"
            + System.lineSeparator()
            + "8"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "y"
            + System.lineSeparator()
            + cycleColumns(8, 40);
    String out = runGame(input);

    assertTrue(countOccurrences(out, "The board rotates 90 degrees clockwise.") >= 2);
    assertTrue(out.contains("|0|1|" + System.lineSeparator()));
    assertTrue(out.contains("The game is a tie."));
  }

  @Test
  void rotationDisabledKeepsTheOrientationFixed() {
    String input =
        "y"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "1"
            + System.lineSeparator()
            + "x"
            + System.lineSeparator()
            + "o"
            + System.lineSeparator()
            + "n"
            + System.lineSeparator()
            + cycleColumns(7, 10);
    String out = runGame(input);

    assertFalse(out.contains("The board rotates"));
    assertFalse(out.contains("|0|1|2|3|4|5|" + System.lineSeparator()));
    assertTrue(endedWithResult(out));
  }

  /**
   * Checks whether a finished session printed a win or tie result.
   *
   * @param out captured terminal output of a completed session
   * @return true when the output contains a win or tie message
   */
  private boolean endedWithResult(String out) {
    return out.contains(" wins!") || out.contains("The game is a tie.");
  }

  /**
   * Counts how many times one piece of text appears in a larger string.
   *
   * @param text text to search
   * @param needle text to count
   * @return the number of non-overlapping occurrences of needle in text
   */
  private int countOccurrences(String text, String needle) {
    int count = 0;
    int index = 0;
    while ((index = text.indexOf(needle, index)) >= 0) {
      count++;
      index += needle.length();
    }
    return count;
  }
}
