package at.tugraz.oop2.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 17.10.2025 15:31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pagination {
    private int skip;
    private int take;
    private Long total;
}
