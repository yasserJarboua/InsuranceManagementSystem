package insurance.domain;

public class ResidenceInsurance extends Insurance {

    @Override
    protected double rateFactor() {
        return 3;
    }
}
