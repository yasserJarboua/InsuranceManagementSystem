package insurance.domain;

public class InvalidAuthenticationException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidAuthenticationException(String err) {
        super(err);
    }
}
