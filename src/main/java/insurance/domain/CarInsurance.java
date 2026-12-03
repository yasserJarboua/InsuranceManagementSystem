package insurance.domain;

public class CarInsurance extends Insurance {

    @Override
    protected double rateFactor() {
        return 2;
    }
}
