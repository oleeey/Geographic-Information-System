package at.tugraz.oop2.pojos;

import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.Data;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 17.10.2025 14:57
 */
@Data
public class Road {
    private String name;
    private BigInteger id;
    @JsonRawValue
    private String geom;
    private Map<String, String> tags;
    private String type;
    private List<BigInteger> child_ids;
}

/*
{
	"name": "Harrachgasse",
	"id": 3997985,
	"geom": {
		"type": "LineString",
		"coordinates": [
			[
				15.4452531,
				47.0758469
			],
			[
				15.4453456,
				47.0758901
			]
		],
		"crs": {
			"type": "name",
			"properties": {
				"name": "EPSG:0"
			}
		}
	},
	"tags": {
		"sidewalk": "both",
		"cycleway:both": "no",
		"surface": "asphalt",
		"lit": "yes",
		"oneway:bicycle": "yes",
		"maxspeed": "30",
		"name": "Harrachgasse",
		"highway": "residential",
		"name:etymology:wikidata": "Q689050",
		"wikidata": "Q106635499",
		"oneway": "yes"
	},
	"type": "residential",
	"child_ids": [
		332085686,
		2921786347
	]
}
 */