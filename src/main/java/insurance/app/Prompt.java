package insurance.app;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Objects;
import java.util.Scanner;

class Prompt {

    private final Scanner input;
    private final PrintStream output;

    Prompt(Scanner input, PrintStream output) {
        this.input = Objects.requireNonNull(input, "input");
        this.output = Objects.requireNonNull(output, "output");
    }

    PrintStream output() {
        return output;
    }

    void say(String message) {
        output.println(message);
    }

    String ask(String label) {
        output.print(label + ": ");
        output.flush();
        return input.nextLine();
    }

    String askText(String label) {
        while (true) {
            String text = ask(label).strip();
            if (!text.isEmpty()) {
                return text;
            }
            say("Please enter a value.");
        }
    }

    String askEmail(String label) {
        while (true) {
            String email = ask(label).strip();
            int at = email.indexOf('@');
            if (at > 0 && at == email.lastIndexOf('@') && email.indexOf('.', at) > at + 1
                    && !email.endsWith(".") && email.chars().noneMatch(Character::isWhitespace)) {
                return email;
            }
            say("Please enter a valid email, for example name@mail.com.");
        }
    }

    String askNewPassword() {
        while (true) {
            String password = ask("Password");
            if (password.isBlank()) {
                say("The password must not be empty.");
                continue;
            }
            if (password.equals(ask("Confirm password"))) {
                return password;
            }
            say("The passwords do not match.");
        }
    }

    int askChoice(String label, int min, int max) {
        while (true) {
            String text = ask(label).strip();
            try {
                int choice = Integer.parseInt(text);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
            }
            say("Please enter a number from " + min + " to " + max + ".");
        }
    }

    double askPrice(String label) {
        while (true) {
            String text = ask(label).strip().replace(',', '.');
            try {
                double price = Double.parseDouble(text);
                if (price >= 0 && Double.isFinite(price)) {
                    return price;
                }
            } catch (NumberFormatException e) {
            }
            say("Please enter a positive number, for example 150 or 99.50.");
        }
    }

    Date askDate(String label) {
        while (true) {
            String text = ask(label + " (yyyy-mm-dd)").strip();
            try {
                LocalDate date = LocalDate.parse(text);
                return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException e) {
                say("Please enter a date like 2026-12-31.");
            }
        }
    }
}
