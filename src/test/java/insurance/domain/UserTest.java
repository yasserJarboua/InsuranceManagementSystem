package insurance.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UserTest {

    @Test
    @DisplayName("builder sets fields")
    void builderSetsFields() {
        User user = TestData.ashley().build();

        assertAll(
                () -> assertEquals("Ashley", user.getFirstName()),
                () -> assertEquals("Ander", user.getLastName()),
                () -> assertEquals("ash@hotmail.com", user.getEmail()),
                () -> assertEquals("112233", user.getPassword()),
                () -> assertEquals(28, user.getAge()),
                () -> assertEquals("Teacher", user.getJob()),
                () -> assertNotNull(user.getLastLogin()));
    }

    @Test
    @DisplayName("same email means equal users")
    void sameEmailMeansEqualUsers() {
        User a = TestData.ashley().build();
        User b = TestData.ashley().firstName("Other").password("2").age(40).build();

        assertAll(
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()));
    }

    @Test
    @DisplayName("new user has no addresses")
    void newUserHasNoAddresses() {
        User user = new User();

        assertTrue(user.getAddressList().isEmpty());
    }

    @Test
    @DisplayName("address list is read-only")
    void addressListIsReadOnly() {
        User user = TestData.ashley().build();

        assertThrows(UnsupportedOperationException.class,
                () -> user.getAddressList().add(new HomeAddress("Rabat")));
    }

    @ParameterizedTest(name = "age {0}")
    @ValueSource(ints = {0, 28})
    @DisplayName("valid age is accepted")
    void validAgeIsAccepted(int age) {
        User user = TestData.ashley().age(age).build();

        assertEquals(age, user.getAge());
    }

    @ParameterizedTest(name = "age {0}")
    @ValueSource(ints = {-1, -30})
    @DisplayName("builder rejects negative age")
    void builderRejectsNegativeAge(int age) {
        User.Builder builder = TestData.ashley().age(age);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    @DisplayName("setAge rejects negative age")
    void setAgeRejectsNegativeAge() {
        User user = new User();

        assertThrows(IllegalArgumentException.class, () -> user.setAge(-1));
    }

    @Test
    @DisplayName("setters update user")
    void settersUpdateUser() {
        User user = new User();

        user.setFirstName("Kübra");
        user.setEmail("kubra@hotmail.com");
        user.setAge(24);

        assertAll(
                () -> assertEquals("Kübra", user.getFirstName()),
                () -> assertEquals("kubra@hotmail.com", user.getEmail()),
                () -> assertEquals(24, user.getAge()));
    }
}
