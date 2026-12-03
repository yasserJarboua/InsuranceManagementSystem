package insurance.domain;

public class TravelInsurance extends Insurance {

    @Override
    protected double rateFactor() {
        return 1.5;
    }
}
