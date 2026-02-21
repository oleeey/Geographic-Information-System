package at.tugraz.oop2.pojos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Review {
    private BigInteger id;
    private String userName;
    private String comment;
    private Integer stars;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
}
