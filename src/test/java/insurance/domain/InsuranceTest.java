package insurance.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class InsuranceTest {

    static Stream<Arguments> insuranceTypes() {
        return Stream.of(
                Arguments.of(Named.of("Car", new CarInsurance()), 200.0),
                Arguments.of(Named.of("Health", new HealthInsurance()), 170.0),
                Arguments.of(Named.of("Residence", new ResidenceInsurance()), 300.0),
                Arguments.of(Named.of("Travel", new TravelInsurance()), 150.0));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("insuranceTypes")
    @DisplayName("calculate applies rate")
    void calculateAppliesRate(Insurance insurance, double expected) {
        insurance.setPrice(100);

        insurance.calculate();

        assertEquals(expected, insurance.getPrice(), 1e-9);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("insuranceTypes")
    @DisplayName("calculate twice gives same price")
    void calculateTwiceGivesSamePrice(Insurance insurance, double expected) {
        insurance.setPrice(100);

        insurance.calculate();
        insurance.calculate();

        assertEquals(expected, insurance.getPrice(), 1e-9);
    }

    @Test
    @DisplayName("price before calculate")
    void priceBeforeCalculate() {
        Insurance car = new CarInsurance();

        car.setPrice(100);

        assertEquals(100.0, car.getPrice(), 1e-9);
    }

    @Test
    @DisplayName("new price after calculate")
    void newPriceAfterCalculate() {
        Insurance car = TestData.carInsurance(100);
        car.calculate();

        car.setPrice(50);
        car.calculate();

        assertEquals(100.0, car.getPrice(), 1e-9);
    }

    @Test
    @DisplayName("zero price")
    void zeroPrice() {
        Insurance car = TestData.carInsurance(0);

        car.calculate();

        assertEquals(0.0, car.getPrice(), 1e-9);
    }

    @ParameterizedTest(name = "setPrice({0})")
    @ValueSource(doubles = {-0.01, -100})
    @DisplayName("negative price is rejected")
    void negativePriceIsRejected(double price) {
        Insurance car = new CarInsurance();

        assertThrows(IllegalArgumentException.class, () -> car.setPrice(price));
    }

    @Test
    @DisplayName("name and dates are stored")
    void nameAndDatesAreStored() {
        Insurance car = new CarInsurance();
        Date start = new Date(0);
        Date end = new Date(1000);

        car.setName("My car");
        car.setStart(start);
        car.setEnd(end);

        assertAll(
                () -> assertEquals("My car", car.getName()),
                () -> assertEquals(start, car.getStart()),
                () -> assertEquals(end, car.getEnd()));
    }

    @Test
    @DisplayName("dates cannot be changed from outside")
    void datesCannotBeChangedFromOutside() {
        Insurance car = new CarInsurance();
        Date start = new Date(0);
        Date end = new Date(1000);
        car.setStart(start);
        car.setEnd(end);

        start.setTime(500);
        end.setTime(500);
        car.getStart().setTime(700);
        car.getEnd().setTime(700);

        assertAll(
                () -> assertEquals(new Date(0), car.getStart()),
                () -> assertEquals(new Date(1000), car.getEnd()));
    }
}
