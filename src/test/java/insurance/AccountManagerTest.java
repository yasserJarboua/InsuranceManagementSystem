package insurance;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Integration tests: AccountManager together with the real Individual, User and Account classes.
 * (AccountManager creates its accounts itself, so they cannot be replaced by stubs yet.)
 */
class AccountManagerTest {

    private AccountManager manager;

    @BeforeEach
    void setUp() {
        manager = new AccountManager();
    }

    @ParameterizedTest(name = "{0} logs in as {2}")
    @CsvSource({
            "ash@hotmail.com,   112233, Ashley",
            "kubra@hotmail.com, 124768, Kübra"     // also checks the UTF-8 encoding fix
    })
    @DisplayName("a seeded user logs in with correct credentials")
    void seededUserLogsIn(String email, String password, String firstName) {
        Account account = manager.login(email, password);

        assertAll(
                () -> assertNotNull(account),
                () -> assertEquals(firstName, account.getUser().getFirstName()),
                () -> assertEquals(Account.AuthenticationStatus.SUCCESS, account.getStatus()));
    }

    @ParameterizedTest(name = "login(\"{0}\", \"{1}\")")
    @CsvSource({
            "ash@hotmail.com,     wrong",    // known user, wrong password
            "nobody@hotmail.com,  112233"    // unknown user
    })
    @DisplayName("BUG-02: wrong credentials return null and print a message instead of throwing InvalidAuthenticationException")
    void wrongCredentialsAreReportedAsAuthenticationFailure(String email, String password) {
        assertThrows(InvalidAuthenticationException.class, () -> manager.login(email, password));
    }

    @Test
    @DisplayName("BUG-01 (integration): a logged-in seeded account has no insurance list")
    void loggedInAccountHasAnInsuranceList() {
        Account account = manager.login("ash@hotmail.com", "112233");

        assertNotNull(account.getInsurances());
    }
}
