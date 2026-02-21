package at.tugraz.oop2.responses;

import at.tugraz.oop2.pojos.Usage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsageResponse {
    private double area;
    private List<Usage> usages;
}
