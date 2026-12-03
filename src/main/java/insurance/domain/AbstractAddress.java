package insurance.domain;

import java.util.Objects;

public abstract class AbstractAddress implements Address {

    private String address;

    protected AbstractAddress(String address) {
        this.address = address;
    }

    @Override
    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return Objects.equals(address, ((AbstractAddress) o).address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(address);
    }
}
