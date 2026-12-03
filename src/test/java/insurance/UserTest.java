package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Unit tests for User. */
class UserTest {

    @Test
    @DisplayName("two users with the same e-mail are equal")
    void usersWithSameEmailAreEqual() {
        User a = new User("Ashley", "Ander", "ash@hotmail.com", "1", "28", "Teacher", new Date());
        User b = new User("Other", "Name", "ash@hotmail.com", "2", "40", "Nurse", new Date());

        assertAll(
                () -> assertEquals(a, b),
                () -> assertEquals(a.hashCode(), b.hashCode()));
    }

    @Test
    @DisplayName("BUG-11: the no-arg constructor leaves the address list null")
    void noArgConstructorInitialisesAddressList() {
        User user = new User();

        assertNotNull(user.getAddressList());
    }

    @ParameterizedTest(name = "age \"{0}\" is rejected")
    @ValueSource(strings = {"-1", "abc", ""})
    @DisplayName("BUG-12: an invalid age (negative, not a number, empty) is accepted, because age is a String")
    void invalidAgeIsRejected(String age) {
        assertThrows(IllegalArgumentException.class,
                () -> new User("Ashley", "Ander", "ash@hotmail.com", "1", age, "Teacher", new Date()));
    }
}
