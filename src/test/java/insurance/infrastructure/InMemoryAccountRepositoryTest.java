package insurance.infrastructure;

import static org.junit.jupiter.api.Assertions.*;

import insurance.domain.Account;
import insurance.domain.Enterprise;
import insurance.domain.Individual;
import insurance.domain.TestData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InMemoryAccountRepositoryTest {

    private InMemoryAccountRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
    }

    @Test
    @DisplayName("finds saved account")
    void findsSavedAccount() {
        Account account = new Individual(TestData.userWithEmail("ash@hotmail.com"));

        repository.save(account);

        assertSame(account, repository.findByEmail("ash@hotmail.com").orElseThrow());
    }

    @Test
    @DisplayName("unknown email finds nothing")
    void unknownEmailFindsNothing() {
        repository.save(new Individual(TestData.userWithEmail("ash@hotmail.com")));

        assertAll(
                () -> assertTrue(repository.findByEmail("nobody@hotmail.com").isEmpty()),
                () -> assertTrue(repository.findByEmail(null).isEmpty()));
    }

    @Test
    @DisplayName("keeps first account per email")
    void keepsFirstAccountPerEmail() {
        Account first = new Individual(TestData.userWithEmail("ash@hotmail.com"));
        repository.save(first);

        repository.save(new Enterprise(TestData.userWithEmail("ash@hotmail.com")));

        assertSame(first, repository.findByEmail("ash@hotmail.com").orElseThrow());
    }

    @Test
    @DisplayName("save rejects null")
    void saveRejectsNull() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }
}
