package insurance.app;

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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    private String runWithKeyboardInput(String text) {
        System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
        Main.main(new String[0]);
        return output.toString(StandardCharsets.UTF_8);
    }

    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines) + System.lineSeparator();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "ash@hotmail.com,   112233, Ashley Ander",
            "kubra@hotmail.com, 124768, Kübra Özgan"
    })
    @DisplayName("login welcomes the user")
    void loginWelcomesUser(String email, String password, String fullName) {
        String printed = runWithKeyboardInput(email + "\n" + password + "\n");

        assertEquals(lines("Email", "Password", "Welcome " + fullName), printed);
    }

    @Test
    @DisplayName("wrong password prints an error")
    void wrongPasswordPrintsError() {
        String printed = assertDoesNotThrow(() -> runWithKeyboardInput("ash@hotmail.com\nwrong\n"));

        assertEquals(lines("Email", "Password", "Email or password is wrong"), printed);
    }
}
