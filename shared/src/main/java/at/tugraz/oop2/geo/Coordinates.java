package at.tugraz.oop2.geo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 09:56
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonFormat(shape=JsonFormat.Shape.ARRAY)
@JsonPropertyOrder({ "longitude", "latitude" })
public class Coordinates {
    public double latitude;
    public double longitude;

    /**
     * Checks whether the provided coordinates contain
     * latitude and longitude values which are in-bounds.
     * @return whether the coordinates are valid.
     */
    @JsonIgnore
    public boolean isValid() {
        boolean latitudeInBounds = latitude >= -90 && latitude <= 90;
        boolean longitudeInBounds = longitude >= -180 && longitude <= 180;
        return latitudeInBounds && longitudeInBounds;
    }

    public double distance(Coordinates other) {
        return Math.sqrt(
                Math.pow(other.getLatitude() - this.latitude, 2) +
                Math.pow(other.getLongitude() - this.longitude, 2));
    }
}
