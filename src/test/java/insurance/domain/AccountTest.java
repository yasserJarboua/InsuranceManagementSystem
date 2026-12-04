package insurance.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class AccountTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = TestData.ashley().build();
    }

    @Test
    @DisplayName("login succeeds")
    void loginSucceeds() throws Exception {
        Account account = new Individual(user);

        account.login("ash@hotmail.com", "112233");

        assertEquals(Account.AuthenticationStatus.SUCCESS, account.getStatus());
    }

    @ParameterizedTest(name = "login(\"{0}\", \"{1}\")")
    @CsvSource({
            "ash@hotmail.com,    wrong",
            "nobody@hotmail.com, 112233",
            "ash@hotmail.com,    ''"
    })
    @DisplayName("login fails with wrong credentials")
    void loginFailsWithWrongCredentials(String email, String password) {
        Account account = new Individual(user);

        InvalidAuthenticationException e = assertThrows(InvalidAuthenticationException.class,
                () -> account.login(email, password));
        assertEquals("Email or password is wrong", e.getMessage());
    }

    @Test
    @DisplayName("failed login keeps status FAIL")
    void failedLoginKeepsStatusFail() {
        Account account = new Individual(user);

        assertThrows(InvalidAuthenticationException.class, () -> account.login("ash@hotmail.com", "wrong"));

        assertEquals(Account.AuthenticationStatus.FAIL, account.getStatus());
    }

    @Test
    @DisplayName("failed login after success sets status FAIL")
    void failedLoginAfterSuccessSetsStatusFail() throws Exception {
        Account account = new Individual(user);
        account.login("ash@hotmail.com", "112233");

        assertThrows(InvalidAuthenticationException.class, () -> account.login("ash@hotmail.com", "wrong"));

        assertEquals(Account.AuthenticationStatus.FAIL, account.getStatus());
    }

    @ParameterizedTest(name = "login({0}, {1})")
    @CsvSource({
            ",                112233",
            "ash@hotmail.com,       "
    })
    @DisplayName("login fails with null credentials")
    void loginFailsWithNullCredentials(String email, String password) {
        Account account = new Individual(user);

        assertThrows(InvalidAuthenticationException.class, () -> account.login(email, password));
    }

    static Stream<Arguments> newAccounts() {
        return Stream.of(
                Arguments.of(Named.of("new Individual(user)", new Individual(TestData.ashley().build()))),
                Arguments.of(Named.of("new Enterprise(user)", new Enterprise(TestData.ashley().build()))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("newAccounts")
    @DisplayName("new account is empty")
    void newAccountIsEmpty(Account account) {
        assertAll(
                () -> assertTrue(account.getInsurances().isEmpty()),
                () -> assertEquals(Account.AuthenticationStatus.FAIL, account.getStatus()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("newAccounts")
    @DisplayName("addInsurance adds and prices")
    void addInsuranceAddsAndPrices(Account account) {
        Insurance car = TestData.carInsurance(100);

        account.addInsurance(car);

        assertAll(
                () -> assertEquals(1, account.getInsurances().size()),
                () -> assertEquals(200.0, car.getPrice(), 1e-9));
    }

    @Test
    @DisplayName("addInsurance adds only to its own account")
    void addInsuranceAddsOnlyToItsOwnAccount() {
        Account account = new Individual(user);
        Account other = new Individual(TestData.userWithEmail("other@hotmail.com"));

        account.addInsurance(TestData.carInsurance(100));

        assertAll(
                () -> assertEquals(1, account.getInsurances().size()),
                () -> assertTrue(other.getInsurances().isEmpty()));
    }

    @Test
    @DisplayName("account requires a user")
    void accountRequiresUser() {
        Account account = new Individual(user);

        assertAll(
                () -> assertThrows(NullPointerException.class, () -> new Individual(null)),
                () -> assertThrows(NullPointerException.class, () -> new Enterprise(null)),
                () -> assertThrows(NullPointerException.class, () -> account.setUser(null)));
    }

    @Test
    @DisplayName("insurance list is read-only")
    void insuranceListIsReadOnly() {
        Account account = new Individual(user);

        assertThrows(UnsupportedOperationException.class,
                () -> account.getInsurances().add(TestData.carInsurance(100)));
    }

    @Test
    @DisplayName("individual adds home address")
    void individualAddsHomeAddress() {
        Account account = new Individual(user);

        account.addAddress("Rabat");

        assertAll(
                () -> assertEquals(1, user.getAddressList().size()),
                () -> assertInstanceOf(HomeAddress.class, user.getAddressList().get(0)),
                () -> assertEquals("Rabat", user.getAddressList().get(0).getAddress()));
    }

    @Test
    @DisplayName("enterprise adds business address")
    void enterpriseAddsBusinessAddress() {
        Account account = new Enterprise(user);

        account.addAddress("Casablanca");

        assertInstanceOf(BusinessAddress.class, user.getAddressList().get(0));
    }

    @Test
    @DisplayName("deleteAdress removes address")
    void deleteAddressRemovesAddress() {
        Account account = new Individual(user);
        account.addAddress("Rabat");
        Address added = user.getAddressList().get(0);

        account.deleteAdress(added);

        assertTrue(user.getAddressList().isEmpty());
    }

    @Test
    @DisplayName("deleteAdress removes equal address")
    void deleteAddressRemovesEqualAddress() {
        Account account = new Individual(user);
        account.addAddress("Rabat");

        account.deleteAdress(new HomeAddress("Rabat"));

        assertTrue(user.getAddressList().isEmpty());
    }
}
