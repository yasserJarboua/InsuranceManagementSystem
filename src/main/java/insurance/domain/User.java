package insurance.domain;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class User {

    private String firstName;
    private String lastName;
    private final String email;
    private String password;
    private int age;
    private String job;
    private final List<Address> addressList = new ArrayList<>();
    private Date lastLogin;

    private User(Builder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.email = builder.email;
        this.password = builder.password;
        this.age = builder.age;
        this.job = builder.job;
        this.lastLogin = copy(builder.lastLogin);
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = validAge(age);
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public List<Address> getAddressList() {
        return List.copyOf(addressList);
    }

    public Date getLastLogin() {
        return copy(lastLogin);
    }

    public void setLastLogin(Date lastLogin) {
        this.lastLogin = copy(lastLogin);
    }

    void addAddress(Address address) {
        addressList.add(address);
    }

    void removeAddress(Address address) {
        addressList.remove(address);
    }

    private static int validAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative");
        }
        return age;
    }

    private static Date copy(Date date) {
        return date == null ? null : new Date(date.getTime());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return email.equals(((User) o).email);
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }

    public static final class Builder {

        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private int age;
        private String job;
        private Date lastLogin;

        private Builder() {
        }

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder age(int age) {
            this.age = age;
            return this;
        }

        public Builder job(String job) {
            this.job = job;
            return this;
        }

        public Builder lastLogin(Date lastLogin) {
            this.lastLogin = lastLogin;
            return this;
        }

        public User build() {
            Objects.requireNonNull(email, "email");
            validAge(age);
            return new User(this);
        }
    }
}
