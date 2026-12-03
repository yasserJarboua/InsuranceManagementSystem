package insurance.domain;

public class Enterprise extends Account {

    public Enterprise() {
    }

    public Enterprise(User user) {
        super(user);
    }

    @Override
    protected Address createAddress(String address) {
        return new BusinessAddress(address);
    }
}
