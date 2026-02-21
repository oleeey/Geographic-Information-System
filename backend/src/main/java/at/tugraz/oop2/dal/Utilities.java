package at.tugraz.oop2.dal;

import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.geo.Coordinates;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 30.11.2025 11:12
 */
public class Utilities {

    private static final List<String> VALID_AMENITIES = List.of(
            "bar",
            "biergarten",
            "cafe",
            "fast_food",
            "food_court",
            "ice_cream",
            "pub",
            "restaurant"
    );

    /**
     * Returns whether we're a valid amenity according to the specs.
     * @param amenity the tag "amenity" of the OSM node
     * @return whether we're a valid amenity according to the specs
     */
    public static boolean isValidAmenity(String amenity) {
        return VALID_AMENITIES.contains(amenity);
    }

    /**
     * Implements the slippy tile conversion of
     * <a href="https://wiki.openstreetmap.org/wiki/Slippy_map_tilenames#Java">OpenStreetMaps</a>
     * @param x tile x position
     * @param zoom zoom
     * @return longitude of the tile
     */
    public static double tileXToLongitude(int x, int zoom) {
        return x / Math.pow(2.0, zoom) * 360.0 - 180;
    }

    /**
     * Implements the slippy tile conversion of
     * <a href="https://wiki.openstreetmap.org/wiki/Slippy_map_tilenames#Java">OpenStreetMaps</a>
     * @param y tile y position
     * @param zoom zoom
     * @return latitude of the tile
     */
    public static double tileYToLatitude(int y, int zoom) {
        double n = Math.PI - (2.0 * Math.PI * y) / Math.pow(2.0, zoom);
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

    /**
     * Converts a slippy tile to a BB
     * @param x tile x position
     * @param y tile y position
     * @param zoom zoom
     * @return bounding box of the tile
     */
    public static BoundingBox tileToBoundingBox(int x, int y, int zoom) {
        return new BoundingBox(
                tileXToLongitude(x, zoom),
                tileYToLatitude(y, zoom),
                tileXToLongitude(x + 1, zoom),
                tileYToLatitude(y + 1, zoom)
        );
    }

    /**
     * Splits a bounding box uniformly into a grid
     * @param area base bounding box
     * @param grid one side of the square grid
     * @return the sub-bounding boxes
     */
    public static BoundingBox[] splitBoundingBox(BoundingBox area, int grid) {
        double deltaLat = Math.abs(area.getNorthWest().latitude - area.getSouthEast().latitude);
        double deltaLng = Math.abs(area.getNorthWest().longitude - area.getSouthEast().longitude);

        deltaLat /= grid;
        deltaLng /= grid;

        BoundingBox[] boundingBoxes = new BoundingBox[grid*grid];
        for (int y = 0; y < grid; y++) {
            for (int x = 0; x < grid; x++) {
                boundingBoxes[y*grid+x] = new BoundingBox(
                        area.getNorthWest().longitude + x * deltaLng,
                        area.getSouthEast().latitude + (y+1) * deltaLat,
                        area.getNorthWest().longitude + (x+1) * deltaLng,
                        area.getSouthEast().latitude + y * deltaLat
                );
            }
        }

        return boundingBoxes;
    }
}
