package insurance.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public abstract class Account implements Comparable<Account> {

    public enum AuthenticationStatus {
        SUCCESS, FAIL
    }

    private static final Comparator<Account> ORDER = Comparator
            .comparing(Account::email)
            .thenComparing(account -> account.getClass().getName());

    private User user;
    private AuthenticationStatus status = AuthenticationStatus.FAIL;
    private final List<Insurance> insurances = new ArrayList<>();

    protected Account(User user) {
        this.user = Objects.requireNonNull(user, "user");
    }

    protected abstract Address createAddress(String address);

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = Objects.requireNonNull(user, "user");
    }

    public AuthenticationStatus getStatus() {
        return status;
    }

    public void setStatus(AuthenticationStatus status) {
        this.status = status;
    }

    public List<Insurance> getInsurances() {
        return List.copyOf(insurances);
    }

    public String email() {
        return user.getEmail();
    }

    public String displayName() {
        return user.fullName();
    }

    public final void addAddress(String address) {
        user.addAddress(createAddress(address));
    }

    public final void deleteAdress(Address address) {
        user.removeAddress(address);
    }

    public final void addInsurance(Insurance insurance) {
        insurance.calculate();
        insurances.add(insurance);
    }

    public final void login(String email, String password) throws InvalidAuthenticationException {
        boolean valid = user.getEmail().equals(email) && password != null && password.equals(user.getPassword());
        if (!valid) {
            status = AuthenticationStatus.FAIL;
            throw new InvalidAuthenticationException("Email or password is wrong");
        }
        status = AuthenticationStatus.SUCCESS;
    }

    @Override
    public int compareTo(Account other) {
        return ORDER.compare(this, other);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return user.equals(((Account) o).user);
    }

    @Override
    public int hashCode() {
        return user.hashCode();
    }
}
