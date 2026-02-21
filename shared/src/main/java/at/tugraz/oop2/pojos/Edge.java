package at.tugraz.oop2.pojos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.LineString;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Edge {
    private long startId;
    private long endId;
    private long wayId;
    private LineString geometry;
    private Map<String, String> tags;
}
