package at.tugraz.oop2.pojos;

import lombok.Data;

import java.math.BigInteger;

@Data
public class Ranking {
    private double overallScore;
    private double averageStars;
    private Integer reviewCount;
    private double distance;
    private BigInteger amenityId;
}
