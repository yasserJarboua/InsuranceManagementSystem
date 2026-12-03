package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Unit tests for Account and its two subclasses (Individual, Enterprise).
 * Covers normal, boundary and abnormal cases of login, insurances and addresses.
 */
class AccountTest {

    private User user;

    static User ashley() {
        return new User("Ashley", "Ander", "ash@hotmail.com", "112233", "28", "Teacher", new Date());
    }

    @BeforeEach
    void setUp() {
        user = ashley();
    }

    // ---------------------------------------------------------------- login

    @Test
    @DisplayName("login with correct credentials sets status to SUCCESS")
    void loginWithCorrectCredentialsSucceeds() throws Exception {
        // Arrange
        Account account = new Individual(user);
        // Act
        account.login("ash@hotmail.com", "112233");
        // Assert
        assertEquals(Account.AuthenticationStatus.SUCCESS, account.getStatus());
    }

    @ParameterizedTest(name = "login(\"{0}\", \"{1}\") is rejected")
    @CsvSource({
            "ash@hotmail.com,    wrong",      // wrong password
            "nobody@hotmail.com, 112233",     // unknown email
            "ash@hotmail.com,    ''"          // empty password
    })
    @DisplayName("login with wrong credentials throws InvalidAuthenticationException")
    void loginWithWrongCredentialsThrows(String email, String password) {
        Account account = new Individual(user);

        InvalidAuthenticationException e = assertThrows(InvalidAuthenticationException.class,
                () -> account.login(email, password));
        assertEquals("Email or password is wrong", e.getMessage());
    }

    @Test
    @DisplayName("BUG-13: login with a null email throws NullPointerException instead of InvalidAuthenticationException")
    void loginWithNullEmailIsRejectedCleanly() {
        Account account = new Individual(user);

        assertThrows(InvalidAuthenticationException.class, () -> account.login(null, "112233"));
    }

    // ------------------------------------------------ construction / insurances

    static Stream<Arguments> accountsCreatedWithAUser() {
        return Stream.of(
                Arguments.of(Named.of("Individual", new Individual(ashley()))),
                Arguments.of(Named.of("Enterprise", new Enterprise(ashley()))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("accountsCreatedWithAUser")
    @DisplayName("BUG-01: an account created with a User starts with an empty insurance list and status FAIL")
    void accountCreatedWithUserIsInitialised(Account account) {
        assertAll(
                () -> assertNotNull(account.getInsurances(), "insurance list is null"),
                () -> assertEquals(Account.AuthenticationStatus.FAIL, account.getStatus(), "status"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("accountsCreatedWithAUser")
    @DisplayName("BUG-01: adding an insurance to an account created with a User crashes")
    void addInsuranceToAccountCreatedWithUser(Account account) {
        CarInsurance car = new CarInsurance();
        car.setPrice(100);

        assertDoesNotThrow(() -> account.addInsurance(account, car));
        assertEquals(1, account.getInsurances().size());
    }

    @Test
    @DisplayName("addInsurance stores the insurance and calculates its price")
    void addInsuranceStoresAndPricesInsurance() {
        Account account = new Individual();   // the no-arg constructor initialises the list
        account.setUser(user);
        CarInsurance car = new CarInsurance();
        car.setPrice(100);

        account.addInsurance(account, car);

        assertAll(
                () -> assertEquals(1, account.getInsurances().size()),
                () -> assertEquals(200.0, car.getPrice(), 1e-9));
    }

    @Test
    @DisplayName("BUG-14 (information hiding): the internal insurance list can be modified from outside, bypassing price calculation")
    void insuranceListCannotBeModifiedFromOutside() {
        Account account = new Individual();
        CarInsurance car = new CarInsurance();
        car.setPrice(100);

        assertThrows(UnsupportedOperationException.class, () -> account.getInsurances().add(car));
    }

    // -------------------------------------------------------------- addresses

    @Test
    @DisplayName("an Individual adds a HomeAddress")
    void individualAddsHomeAddress() {
        Account account = new Individual(user);

        account.addAddress("Rabat");

        assertAll(
                () -> assertEquals(1, user.getAddressList().size()),
                () -> assertInstanceOf(HomeAddress.class, user.getAddressList().get(0)),
                () -> assertEquals("Rabat", user.getAddressList().get(0).getAddress()));
    }

    @Test
    @DisplayName("an Enterprise adds a BusinessAddress")
    void enterpriseAddsBusinessAddress() {
        Account account = new Enterprise(user);

        account.addAddress("Casablanca");

        assertInstanceOf(BusinessAddress.class, user.getAddressList().get(0));
    }

    @Test
    @DisplayName("BUG-09: deleteAdress does nothing (empty method body)")
    void deleteAddressRemovesTheAddress() {
        Account account = new Individual(user);
        account.addAddress("Rabat");
        Address added = user.getAddressList().get(0);

        account.deleteAdress(added);

        assertTrue(user.getAddressList().isEmpty(), "address is still in the list");
    }
}
