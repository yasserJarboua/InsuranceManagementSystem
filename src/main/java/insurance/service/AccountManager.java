package insurance.service;

import insurance.domain.Account;
import insurance.domain.InvalidAuthenticationException;
import java.util.Objects;

public class AccountManager {

    private final AccountRepository accounts;

    public AccountManager(AccountRepository accounts) {
        this.accounts = Objects.requireNonNull(accounts, "accounts");
    }

    public Account login(String email, String password) throws InvalidAuthenticationException {
        Account account = accounts.findByEmail(email)
                .orElseThrow(() -> new InvalidAuthenticationException("Email or password is wrong"));
        account.login(email, password);
        return account;
    }
}
