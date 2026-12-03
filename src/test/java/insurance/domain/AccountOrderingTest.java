package insurance.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AccountOrderingTest {

    private static Account individualWithEmail(String email) {
        return new Individual(TestData.userWithEmail(email));
    }

    @Test
    @DisplayName("same user means equal accounts")
    void sameUserMeansEqualAccounts() {
        Account a = individualWithEmail("ash@hotmail.com");
        Account b = individualWithEmail("ash@hotmail.com");

        assertAll(
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()),
                () -> assertEquals(0, a.compareTo(b)));
    }

    @Test
    @DisplayName("compareTo matches equals")
    void compareToMatchesEquals() {
        User user = TestData.ashley().build();
        Account individual = new Individual(user);
        Account enterprise = new Enterprise(user);

        assertEquals(individual.equals(enterprise), individual.compareTo(enterprise) == 0);
    }

    @Test
    @DisplayName("tree set keeps different users")
    void treeSetKeepsDifferentUsers() {
        Set<Account> accounts = new TreeSet<>();

        accounts.add(individualWithEmail("Aa@mail.com"));
        accounts.add(individualWithEmail("BB@mail.com"));

        assertEquals(2, accounts.size());
    }

    @Test
    @DisplayName("compareTo is transitive")
    void compareToIsTransitive() {
        Account a = individualWithEmail("client25@mail.com");
        Account b = individualWithEmail("client3@mail.com");
        Account c = individualWithEmail("client10@mail.com");

        int ab = Integer.signum(a.compareTo(b));
        int bc = Integer.signum(b.compareTo(c));
        int ca = Integer.signum(c.compareTo(a));

        assertFalse(ab == bc && bc == ca);
    }
}
