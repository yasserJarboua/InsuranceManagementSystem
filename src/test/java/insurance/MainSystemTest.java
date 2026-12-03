package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * System tests: run the whole program (Main) with simulated keyboard input
 * and check what it prints, as a user would see it.
 */
class MainSystemTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void captureOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private void typeOnKeyboard(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("use case 'Log in': correct credentials print a welcome message")
    void correctCredentialsPrintWelcome() {
        typeOnKeyboard("ash@hotmail.com\n112233\n");

        Main.main(new String[0]);

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Welcome Ashley Ander"));
    }

    @Test
    @DisplayName("BUG-03: the program crashes with a NullPointerException when the password is wrong")
    void wrongPasswordDoesNotCrashTheProgram() {
        typeOnKeyboard("ash@hotmail.com\nwrong\n");

        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
