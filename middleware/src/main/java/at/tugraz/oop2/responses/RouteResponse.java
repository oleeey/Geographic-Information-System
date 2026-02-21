package at.tugraz.oop2.responses;

import at.tugraz.oop2.pojos.Road;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RouteResponse {
    private double length;
    private double time;
    private List<Road> roads;
}
