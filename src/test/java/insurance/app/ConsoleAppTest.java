package insurance.app;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Enterprise;
import insurance.domain.Individual;
import insurance.domain.TestData;
import insurance.infrastructure.InMemoryAccountRepository;
import insurance.service.AccountManager;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsoleAppTest {

    private static final String LOGIN = "1\nash@hotmail.com\n112233\n";

    private Account ashley;
    private AccountManager manager;

    @BeforeEach
    void setUp() {
        InMemoryAccountRepository accounts = new InMemoryAccountRepository();
        ashley = new Individual(TestData.ashley().build());
        accounts.save(ashley);
        manager = new AccountManager(accounts);
    }

    private String run(String... lines) {
        return runFromStart(LOGIN + String.join("\n", lines));
    }

    private String runFromStart(String text) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Scanner input = new Scanner(text + "\n");
        new ConsoleApp(input, new PrintStream(bytes, true, StandardCharsets.UTF_8), manager).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("shows user information")
    void showsUserInformation() {
        String printed = run("1", "0");

        assertAll(
                () -> assertTrue(printed.contains("Name:  Ashley Ander")),
                () -> assertTrue(printed.contains("Job:   Teacher")),
                () -> assertTrue(printed.contains("Addresses: none")));
    }

    @Test
    @DisplayName("adds an address")
    void addsAnAddress() {
        String printed = run("2", "Rabat", "1", "0");

        assertAll(
                () -> assertTrue(printed.contains("Address added.")),
                () -> assertTrue(printed.contains("  - Rabat")),
                () -> assertEquals("Rabat", ashley.getUser().getAddressList().get(0).getAddress()));
    }

    @Test
    @DisplayName("deletes an address")
    void deletesAnAddress() {
        ashley.addAddress("Rabat");
        ashley.addAddress("Fez");

        String printed = run("3", "1", "0");

        assertAll(
                () -> assertTrue(printed.contains("Address deleted.")),
                () -> assertEquals(1, ashley.getUser().getAddressList().size()),
                () -> assertEquals("Fez", ashley.getUser().getAddressList().get(0).getAddress()));
    }

    @Test
    @DisplayName("delete can be cancelled")
    void deleteCanBeCancelled() {
        ashley.addAddress("Rabat");

        run("3", "0", "0");

        assertEquals(1, ashley.getUser().getAddressList().size());
    }

    @Test
    @DisplayName("delete without address")
    void deleteWithoutAddress() {
        String printed = run("3", "0");

        assertTrue(printed.contains("You have no address."));
    }

    @Test
    @DisplayName("adds an insurance")
    void addsAnInsurance() {
        String printed = run("4", "1", "My car", "100", "2026-01-01", "2026-12-31", "5", "0");

        assertAll(
                () -> assertTrue(printed.contains("Insurance added. Price: 200.00")),
                () -> assertTrue(printed.contains("- My car (Car), price 200.00, from 2026-01-01 to 2026-12-31")),
                () -> assertEquals(1, ashley.getInsurances().size()));
    }

    @Test
    @DisplayName("shows no insurance")
    void showsNoInsurance() {
        String printed = run("5", "0");

        assertTrue(printed.contains("You have no insurance."));
    }

    @Test
    @DisplayName("invalid menu choice is asked again")
    void invalidMenuChoiceIsAskedAgain() {
        String printed = run("9", "abc", "", "0");

        assertTrue(printed.contains("Please enter a number from 0 to 5."));
    }

    @Test
    @DisplayName("invalid insurance input is asked again")
    void invalidInsuranceInputIsAskedAgain() {
        String printed = run("4", "7", "2", "", "Health plan", "-5", "abc", "100",
                "01/01/2026", "2026-06-01", "2026-01-01", "2026-12-31", "5", "0");

        assertAll(
                () -> assertTrue(printed.contains("Please enter a number from 1 to 4.")),
                () -> assertTrue(printed.contains("Please enter a value.")),
                () -> assertTrue(printed.contains("Please enter a positive number")),
                () -> assertTrue(printed.contains("Please enter a date like 2026-12-31.")),
                () -> assertTrue(printed.contains("The end date must not be before the start date.")),
                () -> assertTrue(printed.contains("- Health plan (Health), price 170.00, from 2026-06-01 to 2026-12-31")));
    }

    @Test
    @DisplayName("log out returns to start menu")
    void logOutReturnsToStartMenu() {
        String printed = run("0", "1", "ash@hotmail.com", "112233", "0", "0");

        assertEquals(2, printed.split("Welcome Ashley Ander", -1).length - 1);
    }

    @Test
    @DisplayName("creates an individual account")
    void createsAnIndividualAccount() {
        String printed = runFromStart("2\n1\nsara@mail.com\nSara\nAli\nsecret\nsecret\n30\nNurse\n0");

        assertAll(
                () -> assertTrue(printed.contains("Account created. You can now log in.")),
                () -> assertTrue(manager.isEmailUsed("sara@mail.com")),
                () -> assertInstanceOf(Individual.class, manager.login("sara@mail.com", "secret")),
                () -> assertEquals("Nurse", manager.login("sara@mail.com", "secret").getUser().getJob()));
    }

    @Test
    @DisplayName("creates an enterprise account")
    void createsAnEnterpriseAccount() throws Exception {
        runFromStart("2\n2\ncontact@acme.com\nAcme\nCorp\npass\npass\n0\nInsurance\n0");

        assertInstanceOf(Enterprise.class, manager.login("contact@acme.com", "pass"));
    }

    @Test
    @DisplayName("create account rejects used email")
    void createAccountRejectsUsedEmail() {
        String printed = runFromStart("2\n1\nash@hotmail.com\n0");

        assertAll(
                () -> assertTrue(printed.contains("This email is already used.")),
                () -> assertFalse(printed.contains("First name")));
    }

    @Test
    @DisplayName("invalid create account input is asked again")
    void invalidCreateAccountInputIsAskedAgain() {
        String printed = runFromStart("2\n3\n1\nsara\nsara@mail\nsara@mail.com\n\nSara\nAli\n"
                + "\na\nb\nsecret\nsecret\n-1\n200\nabc\n30\nNurse\n0");

        assertAll(
                () -> assertTrue(printed.contains("Please enter a number from 1 to 2.")),
                () -> assertTrue(printed.contains("Please enter a valid email")),
                () -> assertTrue(printed.contains("Please enter a value.")),
                () -> assertTrue(printed.contains("The password must not be empty.")),
                () -> assertTrue(printed.contains("The passwords do not match.")),
                () -> assertTrue(printed.contains("Please enter a number from 0 to 150.")),
                () -> assertTrue(printed.contains("Account created. You can now log in.")));
    }

    @Test
    @DisplayName("end of input stops the program")
    void endOfInputStopsTheProgram() {
        String printed = assertDoesNotThrow(() -> run("1"));

        assertTrue(printed.strip().endsWith("Goodbye."));
    }
}
