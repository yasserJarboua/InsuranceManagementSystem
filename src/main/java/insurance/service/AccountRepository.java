package insurance.service;

import insurance.domain.Account;
import java.util.Optional;

public interface AccountRepository {

    Optional<Account> findByEmail(String email);

    void save(Account account);
}
