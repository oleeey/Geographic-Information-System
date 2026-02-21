package at.tugraz.oop2.exceptions;

public class MalformedFilterException extends RuntimeException {
    public MalformedFilterException() {
        super();
    }

    public MalformedFilterException(String message) {
        super(message);
    }
}
