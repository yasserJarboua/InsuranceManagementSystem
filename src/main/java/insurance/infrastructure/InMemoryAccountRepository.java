package insurance.infrastructure;

import insurance.domain.Account;
import insurance.service.AccountRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> accountsByEmail = new HashMap<>();

    @Override
    public Optional<Account> findByEmail(String email) {
        return Optional.ofNullable(accountsByEmail.get(email));
    }

    @Override
    public void save(Account account) {
        Objects.requireNonNull(account, "account");
        accountsByEmail.putIfAbsent(account.email(), account);
    }
}
