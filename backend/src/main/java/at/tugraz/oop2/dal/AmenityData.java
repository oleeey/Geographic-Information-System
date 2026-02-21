package at.tugraz.oop2.dal;

import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 30.11.2025 13:17
 */
@Data
public class AmenityData {

    private long nextId = 1;
    private final Set<ReviewData> reviews = new HashSet<>();
}
