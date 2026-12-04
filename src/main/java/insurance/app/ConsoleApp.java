package insurance.app;

import insurance.domain.Account;
import insurance.domain.InvalidAuthenticationException;
import insurance.service.AccountManager;
import java.io.PrintStream;
import java.util.Objects;
import java.util.Scanner;

public class ConsoleApp {

    private final Scanner input;
    private final PrintStream output;
    private final AccountManager accountManager;

    public ConsoleApp(Scanner input, PrintStream output, AccountManager accountManager) {
        this.input = Objects.requireNonNull(input, "input");
        this.output = Objects.requireNonNull(output, "output");
        this.accountManager = Objects.requireNonNull(accountManager, "accountManager");
    }

    public void run() {
        output.println("Email");
        String email = input.nextLine().strip();
        output.println("Password");
        String password = input.nextLine();

        try {
            Account account = accountManager.login(email, password);
            output.println("Welcome " + account.displayName());
        } catch (InvalidAuthenticationException e) {
            output.println(e.getMessage());
        }
    }
}
