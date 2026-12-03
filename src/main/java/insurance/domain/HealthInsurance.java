package insurance.domain;

public class HealthInsurance extends Insurance {

    @Override
    protected double rateFactor() {
        return 1.7;
    }
}
