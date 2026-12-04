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

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "ash@hotmail.com,   112233, Ashley Ander",
            "yassine@gmail.com, 456789, Yassine Benali"
    })
    @DisplayName("login welcomes the user")
    void loginWelcomesUser(String email, String password, String fullName) {
        String printed = runWithKeyboardInput("1\n" + email + "\n" + password + "\n0\n0\n");

        assertAll(
                () -> assertTrue(printed.contains("Welcome " + fullName)),
                () -> assertTrue(printed.strip().endsWith("Goodbye.")));
    }

    @Test
    @DisplayName("email with spaces around is accepted")
    void emailWithSpacesAroundIsAccepted() {
        String printed = runWithKeyboardInput("1\n  ash@hotmail.com  \n112233\n0\n0\n");

        assertTrue(printed.contains("Welcome Ashley Ander"));
    }

    @Test
    @DisplayName("whole password line is checked")
    void wholePasswordLineIsChecked() {
        String printed = runWithKeyboardInput("1\nash@hotmail.com\n112233 extra\n");

        assertAll(
                () -> assertTrue(printed.contains("Email or password is wrong")),
                () -> assertFalse(printed.contains("Welcome")));
    }

    @Test
    @DisplayName("wrong password prints an error")
    void wrongPasswordPrintsError() {
        String printed = assertDoesNotThrow(() -> runWithKeyboardInput("1\nash@hotmail.com\nwrong\n"));

        assertTrue(printed.contains("Email or password is wrong"));
    }

    @Test
    @DisplayName("second attempt can succeed")
    void secondAttemptCanSucceed() {
        String printed = runWithKeyboardInput("1\nash@hotmail.com\nwrong\nash@hotmail.com\n112233\n0\n0\n");

        assertAll(
                () -> assertTrue(printed.contains("Email or password is wrong")),
                () -> assertTrue(printed.contains("Welcome Ashley Ander")));
    }

    @Test
    @DisplayName("three failed attempts stop the program")
    void threeFailedAttemptsStopTheProgram() {
        String printed = runWithKeyboardInput("1\na\nb\nc\nd\ne\nf\nash@hotmail.com\n112233\n");

        assertAll(
                () -> assertTrue(printed.contains("Too many failed attempts.")),
                () -> assertFalse(printed.contains("Welcome")));
    }

    @Test
    @DisplayName("create account then log in")
    void createAccountThenLogIn() {
        String printed = runWithKeyboardInput("2\n1\nsara@mail.com\nSara\nAli\nsecret\nsecret\n30\nNurse\n"
                + "1\nsara@mail.com\nsecret\n0\n0\n");

        assertAll(
                () -> assertTrue(printed.contains("Account created. You can now log in.")),
                () -> assertTrue(printed.contains("Welcome Sara Ali")),
                () -> assertTrue(printed.strip().endsWith("Goodbye.")));
    }
}
