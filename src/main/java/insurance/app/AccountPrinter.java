package insurance.app;

import insurance.domain.Account;
import insurance.domain.Address;
import insurance.domain.User;
import java.io.PrintStream;
import java.util.Objects;

public class AccountPrinter {

    private final PrintStream output;

    public AccountPrinter(PrintStream output) {
        this.output = Objects.requireNonNull(output, "output");
    }

    public void showUserInfo(Account account) {
        User user = account.getUser();
        output.println(user.getFirstName() + " " + user.getLastName() + "\n"
                + user.getAge() + " " + "\n" + user.getEmail() + "\n" + user.getJob());
        for (Address address : user.getAddressList()) {
            output.println(address.getAddress());
        }
    }
}
