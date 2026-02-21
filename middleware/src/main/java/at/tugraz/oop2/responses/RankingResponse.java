package at.tugraz.oop2.responses;

import at.tugraz.oop2.pojos.Ranking;
import at.tugraz.oop2.pojos.Review;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RankingResponse {
    private List<Ranking> rankings;
}
