package exception;

public class NotNullException extends RuntimeException {

    public NotNullException(String field) {
        super(String.format("%s cannot be null", field));
    }

}
