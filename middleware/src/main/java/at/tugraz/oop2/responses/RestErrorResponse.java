package at.tugraz.oop2.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 08:32
 */
@Data
@AllArgsConstructor
public class RestErrorResponse {
    private String message;
}
