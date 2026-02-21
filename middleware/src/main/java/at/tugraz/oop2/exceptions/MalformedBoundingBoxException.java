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
 * Created: 18.10.2025 08:54
 */
public class MalformedBoundingBoxException extends IllegalArgumentException {
    public MalformedBoundingBoxException() {
        super();
    }

    public MalformedBoundingBoxException(String s) {
        super(s);
    }

    public MalformedBoundingBoxException(String message, Throwable cause) {
        super(message, cause);
    }

    public MalformedBoundingBoxException(Throwable cause) {
        super(cause);
    }
}
