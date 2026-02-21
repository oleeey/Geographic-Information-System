package at.tugraz.oop2.responses;

import at.tugraz.oop2.pojos.Road;
import lombok.Data;

import java.util.List;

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
public class RoadsResponse {
    private List<Road> entries;
    private Pagination paging;
}
