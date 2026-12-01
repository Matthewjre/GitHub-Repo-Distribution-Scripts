package cpsc2150.connect4.views;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cpsc2150.connect4.models.ConnectBoard;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the terminal view. Input is delivered by redirecting System.in to a script, and printed
 * output is captured by redirecting System.out, so the tests exercise the same console behavior a
 * user sees. Each view object is created while the redirects are active, because its scanner binds
 * to System.in at construction.
 */
class Connect4AppTest {
  private final InputStream originalIn = System.in;
  private final PrintStream originalOut = System.out;
  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  @AfterEach
  void restoreStreams() {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  /**
   * Runs one action with the given input script and captures everything printed during it.
   *
   * @param input lines the user types during the action
   * @param action view interaction to run
   */
  private void runWithInput(String input, Runnable action) {
    System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
    System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    action.run();
  }

  @Test
  void promptStringReturnsTheTrimmedResponse() {
    String[] observed = new String[1];

    runWithInput(
        "  hello  " + System.lineSeparator(),
        () -> observed[0] = new Connect4App().promptString("Enter text: "));

    assertEquals("hello", observed[0]);
  }

  @Test
  void promptStringRejectsBlankResponsesThenAcceptsText() {
    String[] observed = new String[1];

    runWithInput(
        System.lineSeparator() + System.lineSeparator() + "ok" + System.lineSeparator(),
        () -> observed[0] = new Connect4App().promptString("Enter text: "));

    assertEquals("ok", observed[0]);
    assertEquals(2, countOccurrences(captured(), "Please enter a non-empty response."));
  }

  @Test
  void promptIntReturnsAValueInsideTheRange() {
    int[] observed = new int[1];

    runWithInput(
        "5" + System.lineSeparator(),
        () -> observed[0] = new Connect4App().promptInt("Pick: ", 1, 8));

    assertEquals(5, observed[0]);
  }

  @Test
  void promptIntRejectsMissingInvalidAndOutOfRangeNumbers() {
    int[] observed = new int[1];

    runWithInput(
        "abc"
            + System.lineSeparator()
            + "0"
            + System.lineSeparator()
            + "9"
            + System.lineSeparator()
            + "7"
            + System.lineSeparator(),
        () -> observed[0] = new Connect4App().promptInt("Pick: ", 1, 8));

    assertEquals(7, observed[0]);
    assertEquals(3, countOccurrences(captured(), "Please enter a whole number between 1 and 8."));
  }

  @Test
  void promptYesNoAcceptsYesAndNoInAnyCase() {
    boolean[] observed = new boolean[2];

    runWithInput(
        "y" + System.lineSeparator() + "NO" + System.lineSeparator(),
        () -> {
          Connect4App app = new Connect4App();
          observed[0] = app.promptYesNo("Play?");
          observed[1] = app.promptYesNo("Play again?");
        });

    assertTrue(observed[0]);
    assertFalse(observed[1]);
  }

  @Test
  void promptYesNoRejectsAnUnrecognizedAnswerThenAcceptsNo() {
    boolean[] observed = new boolean[1];

    runWithInput(
        "maybe" + System.lineSeparator() + "n" + System.lineSeparator(),
        () -> observed[0] = new Connect4App().promptYesNo("Play?"));

    assertFalse(observed[0]);
    assertEquals(1, countOccurrences(captured(), "Please answer yes or no."));
  }

  @Test
  void displayMessagePrintsTheTextOnItsOwnLine() {
    runWithInput("", () -> new Connect4App().displayMessage("Welcome to Connect4!"));

    assertEquals("Welcome to Connect4!" + System.lineSeparator(), captured());
  }

  @Test
  void displayBoardPrintsTheBoardRepresentation() {
    ConnectBoard board = new ConnectBoard();
    board.dropToken(0, 'X');

    runWithInput("", () -> new Connect4App().displayBoard(board));

    assertTrue(captured().startsWith("|0|1|2|3|4|5|6|" + System.lineSeparator()));
    assertTrue(captured().contains("|X| | | | | | |" + System.lineSeparator()));
  }

  @Test
  void getInputReadsFromTheTerminalInputStream() {
    int[] observed = new int[1];

    runWithInput(
        "42" + System.lineSeparator(), () -> observed[0] = new Connect4App().getInput().nextInt());

    assertEquals(42, observed[0]);
  }

  @Test
  void runDeclinesAGameAndPrintsOnlyTheWelcomeAndStartPrompt() {
    runWithInput("n" + System.lineSeparator(), () -> new Connect4App().run());

    assertTrue(captured().contains("Welcome to Connect4!"));
    assertTrue(captured().contains("Start a new game? [y/n]: "));
    assertFalse(captured().contains("Choose a board"));
  }

  @Test
  void mainDeclinesAGameAndExits() {
    runWithInput("n" + System.lineSeparator(), () -> Connect4App.main(new String[0]));

    assertTrue(captured().contains("Welcome to Connect4!"));
    assertFalse(captured().contains("Choose a board"));
  }

  /**
   * Returns the text printed by the most recent runWithInput call.
   *
   * @return the captured terminal output
   */
  private String captured() {
    return out.toString();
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
