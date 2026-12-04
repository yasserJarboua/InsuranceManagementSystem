package insurance.app;

import insurance.domain.Account;
import insurance.domain.InvalidAuthenticationException;
import insurance.service.AccountManager;
import java.io.PrintStream;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleApp {

    private static final int MAX_ATTEMPTS = 3;

    private final Prompt prompt;
    private final AccountManager accountManager;

    public ConsoleApp(Scanner input, PrintStream output, AccountManager accountManager) {
        this.prompt = new Prompt(input, output);
        this.accountManager = Objects.requireNonNull(accountManager, "accountManager");
    }

    public void run() {
        prompt.say("=== Insurance Management System ===");
        try {
            startMenu();
        } catch (NoSuchElementException e) {
            prompt.say("");
        }
        prompt.say("Goodbye.");
    }

    private void startMenu() {
        while (true) {
            prompt.say("");
            prompt.say("1. Log in");
            prompt.say("2. Create account");
            prompt.say("0. Exit");
            int choice = prompt.askChoice("Choice", 0, 2);
            prompt.say("");
            if (choice == 0) {
                return;
            }
            if (choice == 2) {
                new CreateAccountForm(prompt, accountManager).run();
                continue;
            }
            Optional<Account> account = login();
            if (account.isEmpty()) {
                prompt.say("Too many failed attempts.");
                return;
            }
            prompt.say("Welcome " + account.get().displayName());
            new AccountMenu(prompt, account.get()).run();
        }
    }

    private Optional<Account> login() {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String email = prompt.ask("Email").strip();
            String password = prompt.ask("Password");
            try {
                return Optional.of(accountManager.login(email, password));
            } catch (InvalidAuthenticationException e) {
                prompt.say(e.getMessage());
            }
        }
        return Optional.empty();
    }
}
