package insurance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for Insurance pricing.
 * Equivalence partitions for the base price: negative (invalid), zero (boundary), positive (normal).
 * One partition per insurance type: Car x2, Health x1.7, Residence x3, Travel x1.5.
 */
class InsuranceTest {

    static Stream<Arguments> insuranceTypes() {
        return Stream.of(
                Arguments.of(Named.of("Car", new CarInsurance()), 200.0),
                Arguments.of(Named.of("Health", new HealthInsurance()), 170.0),
                Arguments.of(Named.of("Residence", new ResidenceInsurance()), 300.0),
                Arguments.of(Named.of("Travel", new TravelInsurance()), 150.0));
    }

    @ParameterizedTest(name = "{0} insurance on a base price of 100 costs {1}")
    @MethodSource("insuranceTypes")
    @DisplayName("price = base price x type factor")
    void priceIsBasePriceTimesTypeFactor(Insurance insurance, double expected) {
        // Arrange
        insurance.setPrice(100);
        // Act
        insurance.calculate();
        // Assert
        assertEquals(expected, insurance.getPrice(), 1e-9);
    }

    @ParameterizedTest(name = "{0} insurance")
    @MethodSource("insuranceTypes")
    @DisplayName("BUG-07: calculate() is not idempotent, calling it twice multiplies the price again")
    void calculatingTwiceGivesTheSamePrice(Insurance insurance, double expected) {
        insurance.setPrice(100);

        insurance.calculate();
        insurance.calculate();

        assertEquals(expected, insurance.getPrice(), 1e-9);
    }

    @Test
    @DisplayName("boundary: a base price of 0 gives a price of 0")
    void zeroBasePriceGivesZero() {
        Insurance car = new CarInsurance();
        car.setPrice(0);

        car.calculate();

        assertEquals(0.0, car.getPrice(), 1e-9);
    }

    @ParameterizedTest(name = "setPrice({0}) is rejected")
    @ValueSource(doubles = {-0.01, -100})
    @DisplayName("BUG-08: a negative price is accepted")
    void negativePriceIsRejected(double price) {
        Insurance car = new CarInsurance();

        assertThrows(IllegalArgumentException.class, () -> car.setPrice(price));
    }
}
