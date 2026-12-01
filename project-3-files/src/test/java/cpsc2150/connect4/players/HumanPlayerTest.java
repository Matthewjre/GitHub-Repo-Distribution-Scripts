package cpsc2150.connect4.players;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import cpsc2150.connect4.models.ConnectBoard;
import cpsc2150.connect4.models.IConnectBoard;
import java.util.Scanner;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Tests for HumanPlayer behavior that can be tested without manual console input.
 *
 * <p>If HumanPlayer still reads from a private Scanner tied directly to System.in,
 * do not write tests that require a person to type while Gradle is running. You may
 * add a constructor that accepts a Scanner for testing, but do not remove the original
 * constructor.
 */
class HumanPlayerTest {

    @Test
    @Disabled("Replace this placeholder with HumanPlayer tests from your test plan.")
    void replaceWithHumanPlayerTests() {
        assertNotNull(HumanPlayer.class);
        assertNotNull(IPlayer.class);
        assertNotNull(IConnectBoard.class);
        assertNotNull(ConnectBoard.class);
        assertNotNull(Scanner.class);
    }
}
