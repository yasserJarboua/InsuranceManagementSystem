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
            .comparing(Account::emailOrNull, Comparator.nullsFirst(Comparator.<String>naturalOrder()))
            .thenComparing(account -> account.getClass().getName());

    private User user;
    private AuthenticationStatus status = AuthenticationStatus.FAIL;
    private final List<Insurance> insurances = new ArrayList<>();

    protected Account() {
    }

    protected Account(User user) {
        this.user = user;
    }

    protected abstract Address createAddress(String address);

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public final void addInsurance(Account account, Insurance insurance) {
        insurance.calculate();
        account.insurances.add(insurance);
    }

    public final void login(String email, String password) throws InvalidAuthenticationException {
        boolean valid = email != null && password != null
                && email.equals(user.getEmail()) && password.equals(user.getPassword());
        if (!valid) {
            throw new InvalidAuthenticationException("Email or password is wrong");
        }
        status = AuthenticationStatus.SUCCESS;
    }

    private String emailOrNull() {
        return user == null ? null : user.getEmail();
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
        return Objects.equals(user, ((Account) o).user);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user);
    }
}
