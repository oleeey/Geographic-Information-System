package at.tugraz.oop2.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 08:50
 */
public class NegativeIdException extends IllegalArgumentException {
    public NegativeIdException() {
        super();
    }

    public NegativeIdException(String s) {
        super(s);
    }

    public NegativeIdException(String message, Throwable cause) {
        super(message, cause);
    }

    public NegativeIdException(Throwable cause) {
        super(cause);
    }
}
