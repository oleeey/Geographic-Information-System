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
 * Created: 18.10.2025 08:56
 */
public class MalformedCoordinatesException extends IllegalArgumentException {
    public MalformedCoordinatesException() {
        super();
    }

    public MalformedCoordinatesException(String s) {
        super(s);
    }

    public MalformedCoordinatesException(String message, Throwable cause) {
        super(message, cause);
    }

    public MalformedCoordinatesException(Throwable cause) {
        super(cause);
    }
}
