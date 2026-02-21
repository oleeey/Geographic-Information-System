package at.tugraz.oop2.responses;

import at.tugraz.oop2.pojos.Amenity;
import lombok.Data;

import java.util.List;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 17.10.2025 14:40
 */
@Data
public class AmenitiesResponse {
    private List<Amenity> entries;
    private Pagination paging;
}
