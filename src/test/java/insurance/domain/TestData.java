package insurance.domain;

import java.util.Date;

public final class TestData {

    private TestData() {
    }

    public static User.Builder ashley() {
        return User.builder()
                .firstName("Ashley")
                .lastName("Ander")
                .email("ash@hotmail.com")
                .password("112233")
                .age(28)
                .job("Teacher")
                .lastLogin(new Date());
    }

    public static User userWithEmail(String email) {
        return ashley().email(email).build();
    }

    public static Insurance carInsurance(double price) {
        Insurance car = new CarInsurance();
        car.setPrice(price);
        return car;
    }
}
