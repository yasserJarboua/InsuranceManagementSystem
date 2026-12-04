package insurance.service;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Individual;
import insurance.domain.InvalidAuthenticationException;
import insurance.domain.TestData;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AccountManagerTest {

    private Account ashley;
    private AccountManager manager;
    private StubAccountRepository repository;

    static final class StubAccountRepository implements AccountRepository {

        private final Account account;
        private final List<Account> saved = new ArrayList<>();

        StubAccountRepository(Account account) {
            this.account = account;
        }

        @Override
        public Optional<Account> findByEmail(String email) {
            return account.email().equals(email) ? Optional.of(account) : Optional.empty();
        }

        @Override
        public void save(Account account) {
            saved.add(account);
        }
    }

    @BeforeEach
    void setUp() {
        ashley = new Individual(TestData.ashley().build());
        repository = new StubAccountRepository(ashley);
        manager = new AccountManager(repository);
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

    @Test
    @DisplayName("create account saves new account")
    void createAccountSavesNewAccount() throws EmailAlreadyUsedException {
        Account sara = new Individual(TestData.userWithEmail("sara@mail.com"));

        manager.createAccount(sara);

        assertEquals(List.of(sara), repository.saved);
    }

    @Test
    @DisplayName("create account rejects used email")
    void createAccountRejectsUsedEmail() {
        Account copy = new Individual(TestData.userWithEmail("ash@hotmail.com"));

        assertAll(
                () -> assertThrows(EmailAlreadyUsedException.class, () -> manager.createAccount(copy)),
                () -> assertTrue(repository.saved.isEmpty()));
    }

    @Test
    @DisplayName("isEmailUsed")
    void isEmailUsed() {
        assertAll(
                () -> assertTrue(manager.isEmailUsed("ash@hotmail.com")),
                () -> assertFalse(manager.isEmailUsed("sara@mail.com")));
    }
}
