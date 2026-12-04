package insurance.app;

import insurance.domain.Account;
import insurance.domain.Address;
import insurance.domain.Insurance;
import insurance.domain.User;
import java.io.PrintStream;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AccountPrinter {

    private final PrintStream output;

    public AccountPrinter(PrintStream output) {
        this.output = Objects.requireNonNull(output, "output");
    }

    public void showUserInfo(Account account) {
        User user = account.getUser();
        output.println("Name:  " + user.fullName());
        output.println("Age:   " + user.getAge());
        output.println("Email: " + user.getEmail());
        output.println("Job:   " + user.getJob());
        List<Address> addresses = user.getAddressList();
        if (addresses.isEmpty()) {
            output.println("Addresses: none");
            return;
        }
        output.println("Addresses:");
        for (Address address : addresses) {
            output.println("  - " + address.getAddress());
        }
    }

    public void showInsurances(Account account) {
        List<Insurance> insurances = account.getInsurances();
        if (insurances.isEmpty()) {
            output.println("You have no insurance.");
            return;
        }
        for (Insurance insurance : insurances) {
            output.println("- " + insurance.getName()
                    + " (" + insurance.getClass().getSimpleName().replace("Insurance", "") + ")"
                    + ", price " + formatPrice(insurance.getPrice())
                    + ", from " + formatDate(insurance.getStart())
                    + " to " + formatDate(insurance.getEnd()));
        }
    }

    static String formatPrice(double price) {
        return String.format(Locale.ROOT, "%.2f", price);
    }

    private static String formatDate(Date date) {
        return date == null ? "-" : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }
}
