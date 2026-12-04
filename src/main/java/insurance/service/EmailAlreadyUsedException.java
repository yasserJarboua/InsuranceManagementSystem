package insurance.service;

public class EmailAlreadyUsedException extends Exception {

    private static final long serialVersionUID = 1L;

    public EmailAlreadyUsedException(String email) {
        super("This email is already used: " + email);
    }
}
