package insurance.domain;

public class Individual extends Account {

    public Individual() {
    }

    public Individual(User user) {
        super(user);
    }

    @Override
    protected Address createAddress(String address) {
        return new HomeAddress(address);
    }
}
