package at.tugraz.oop2.mock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OsmNode {

    private long id;
    private double lon; // x-coordinate
    private double lat; // y-coordinate
    private Map<String, String> tags = new HashMap<>(); // k (key); v (value)
}
