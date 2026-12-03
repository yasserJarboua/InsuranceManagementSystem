package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for equals / hashCode / compareTo of Account.
 * AccountManager stores accounts in a TreeSet, so compareTo must be a valid total order
 * that is consistent with equals; otherwise the set loses or misplaces accounts.
 */
class AccountOrderingTest {

    private static Account individualWithEmail(String email) {
        return new Individual(new User("First", "Last", email, "pw", "30", "Job", new Date()));
    }

    @Test
    @DisplayName("two accounts of the same type and same user email are equal and have the same hashCode")
    void accountsWithSameEmailAreEqual() {
        Account a = individualWithEmail("ash@hotmail.com");
        Account b = individualWithEmail("ash@hotmail.com");

        assertAll(
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()),
                () -> assertEquals(0, a.compareTo(b)));
    }

    @Test
    @DisplayName("BUG-04: compareTo is inconsistent with equals (Individual vs Enterprise of the same user)")
    void compareToIsConsistentWithEquals() {
        User user = new User("First", "Last", "ash@hotmail.com", "pw", "30", "Job", new Date());
        Account individual = new Individual(user);
        Account enterprise = new Enterprise(user);

        assertEquals(individual.equals(enterprise), individual.compareTo(enterprise) == 0,
                "equals() and compareTo() disagree");
    }

    @Test
    @DisplayName("BUG-05: two different users whose e-mails share a hashCode collapse into one TreeSet entry")
    void treeSetKeepsAccountsWithCollidingHashCodes() {
        // "Aa" and "BB" have the same String.hashCode(), so these e-mails do too
        Set<Account> accounts = new TreeSet<>();

        accounts.add(individualWithEmail("Aa@mail.com"));
        accounts.add(individualWithEmail("BB@mail.com"));

        assertEquals(2, accounts.size(), "one account was silently dropped");
    }

    @Test
    @DisplayName("BUG-06: compareTo (hashCode subtraction) overflows and is not transitive")
    void compareToIsTransitive() {
        // e-mails chosen so that their account hashCodes are about 0, +1.6e9 and -1.5e9:
        // the subtraction b - c overflows int and becomes negative
        Account a = individualWithEmail("client25@mail.com");
        Account b = individualWithEmail("client3@mail.com");
        Account c = individualWithEmail("client10@mail.com");

        int ab = Integer.signum(a.compareTo(b));
        int bc = Integer.signum(b.compareTo(c));
        int ca = Integer.signum(c.compareTo(a));

        // in a total order, a < b < c < a (or the reverse) is impossible
        assertFalse(ab == bc && bc == ca, "compareTo forms a cycle: a < b, b < c and c < a");
    }
}
