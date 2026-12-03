package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Unit tests for AddressManager and the Address value classes. */
class AddressManagerTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Ashley", "Ander", "ash@hotmail.com", "1", "28", "Teacher", new Date());
    }

    @Test
    @DisplayName("addAddress adds the address to the user")
    void addAddressAddsToUser() {
        AddressManager.addAddress(user, new HomeAddress("Rabat"));

        assertEquals(1, user.getAddressList().size());
    }

    @Test
    @DisplayName("deleteAdress removes the same address instance")
    void deleteSameInstanceRemovesIt() {
        Address rabat = new HomeAddress("Rabat");
        AddressManager.addAddress(user, rabat);

        AddressManager.deleteAdress(user, rabat);

        assertTrue(user.getAddressList().isEmpty());
    }

    @Test
    @DisplayName("BUG-10: an equal address cannot be deleted because Address classes do not override equals")
    void deleteEqualAddressRemovesIt() {
        AddressManager.addAddress(user, new HomeAddress("Rabat"));

        AddressManager.deleteAdress(user, new HomeAddress("Rabat"));

        assertTrue(user.getAddressList().isEmpty(), "address is still in the list");
    }
}
