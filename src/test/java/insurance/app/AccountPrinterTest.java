package insurance.app;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Individual;
import insurance.domain.Insurance;
import insurance.domain.TestData;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AccountPrinterTest {

    private final String ls = System.lineSeparator();
    private ByteArrayOutputStream bytes;
    private AccountPrinter printer;
    private Account account;

    @BeforeEach
    void setUp() {
        bytes = new ByteArrayOutputStream();
        printer = new AccountPrinter(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        account = new Individual(TestData.ashley().build());
    }

    private String printed() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("prints user info")
    void printsUserInfo() {
        account.addAddress("Rabat");
        account.addAddress("Fez");

        printer.showUserInfo(account);

        assertEquals("Name:  Ashley Ander" + ls
                + "Age:   28" + ls
                + "Email: ash@hotmail.com" + ls
                + "Job:   Teacher" + ls
                + "Addresses:" + ls
                + "  - Rabat" + ls
                + "  - Fez" + ls, printed());
    }

    @Test
    @DisplayName("prints insurances")
    void printsInsurances() {
        Insurance car = TestData.carInsurance(100);
        car.setName("My car");
        account.addInsurance(car);

        printer.showInsurances(account);

        assertEquals("- My car (Car), price 200.00, from - to -" + ls, printed());
    }

    @Test
    @DisplayName("prints empty lists")
    void printsEmptyLists() {
        printer.showUserInfo(account);
        printer.showInsurances(account);

        assertAll(
                () -> assertTrue(printed().contains("Addresses: none")),
                () -> assertTrue(printed().contains("You have no insurance.")));
    }
}
