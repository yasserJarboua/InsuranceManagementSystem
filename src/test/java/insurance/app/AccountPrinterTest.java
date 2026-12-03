package insurance.app;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Individual;
import insurance.domain.TestData;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AccountPrinterTest {

    @Test
    @DisplayName("prints user info")
    void printsUserInfo() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        AccountPrinter printer = new AccountPrinter(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        Account account = new Individual(TestData.ashley().build());
        account.addAddress("Rabat");
        account.addAddress("Fez");
        String ls = System.lineSeparator();

        printer.showUserInfo(account);

        assertEquals("Ashley Ander\n28 \nash@hotmail.com\nTeacher" + ls + "Rabat" + ls + "Fez" + ls,
                bytes.toString(StandardCharsets.UTF_8));
    }
}
