package insurance.service;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Individual;
import insurance.domain.InvalidAuthenticationException;
import insurance.domain.TestData;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AccountManagerTest {

    private Account ashley;
    private AccountManager manager;

    static final class StubAccountRepository implements AccountRepository {

        private final Account account;

        StubAccountRepository(Account account) {
            this.account = account;
        }

        @Override
        public Optional<Account> findByEmail(String email) {
            return account.email().equals(email) ? Optional.of(account) : Optional.empty();
        }

        @Override
        public void save(Account account) {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setUp() {
        ashley = new Individual(TestData.ashley().build());
        manager = new AccountManager(new StubAccountRepository(ashley));
    }

    @Test
    @DisplayName("login returns account")
    void loginReturnsAccount() throws InvalidAuthenticationException {
        Account account = manager.login("ash@hotmail.com", "112233");

        assertAll(
                () -> assertSame(ashley, account),
                () -> assertEquals(Account.AuthenticationStatus.SUCCESS, account.getStatus()));
    }

    @ParameterizedTest(name = "login(\"{0}\", \"{1}\")")
    @CsvSource({
            "ash@hotmail.com,     wrong",
            "nobody@hotmail.com,  112233"
    })
    @DisplayName("login fails with wrong credentials")
    void loginFailsWithWrongCredentials(String email, String password) {
        InvalidAuthenticationException e = assertThrows(InvalidAuthenticationException.class,
                () -> manager.login(email, password));

        assertEquals("Email or password is wrong", e.getMessage());
    }

    @ParameterizedTest(name = "login({0}, {1})")
    @CsvSource({
            ",                112233",
            "ash@hotmail.com,       "
    })
    @DisplayName("login fails with null credentials")
    void loginFailsWithNullCredentials(String email, String password) {
        assertThrows(InvalidAuthenticationException.class, () -> manager.login(email, password));
    }
}
