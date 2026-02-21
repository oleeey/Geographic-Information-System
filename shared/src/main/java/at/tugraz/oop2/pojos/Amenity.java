package at.tugraz.oop2.pojos;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;

import java.math.BigInteger;
import java.util.Map;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 17.10.2025 14:27
 */
@Data
public class Amenity {
    private String name;
    private BigInteger id;
    @JsonRawValue
    private String geom;
    private Map<String, String> tags;
    private String type;
}

/*
{
	"name": "Casineum",
	"id": 31625435,
	"geom": {
		"type": "Point",
		"coordinates": [
			15.4379613,
			47.0699068
		],
		"crs": {
			"type": "name",
			"properties": {
				"name": "EPSG:0"
			}
		}
	},
	"tags": {
		"toilets:wheelchair": "yes",
		"wheelchair": "yes",
		"amenity": "theatre",
		"name": "Casineum"
	},
	"type": "theatre"
}
 */