package at.tugraz.oop2.geo;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.geotools.geometry.jts.GeometryBuilder;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;
import org.opengis.referencing.operation.TransformException;

import static at.tugraz.oop2.geo.Circle.*;


/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 10:01
 */
@Data
@AllArgsConstructor
public class BoundingBox {
    private Coordinates northWest;
    private Coordinates southEast;

    public BoundingBox(double west, double north, double east, double south) {
        this.northWest = new Coordinates(north, west);
        this.southEast = new Coordinates(south, east);
    }

    /**
     * Checks whether this bounding box is valid.
     * The bounding box is invalid if its coordinates
     * are invalid or the south north of the north is.
     *
     * @return whether the bounding box is valid
     * @implNote Because the earth is a donut, the
     * longitude is always valid as it wraps around.
     */
    public boolean isValid() {
        boolean validCoordinates = northWest.isValid() && southEast.isValid();
        boolean isNorthOfSouth = northWest.getLatitude() >= southEast.getLatitude();
        return validCoordinates && isNorthOfSouth;
    }

    // builds a rectangle from bbox in epsg:4326 and transforms it with TRANSFORM to 31256
    // then runs intersect against 31256 geometries
    public boolean intersects(Geometry geometry) {
        try {
            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
            Polygon box = geometryBuilder.box(northWest.getLongitude(), southEast.getLatitude(), southEast.getLongitude(), northWest.getLatitude());
            Geometry boxGeometry = JTS.transform(box, TRANSFORM);
            return boxGeometry.intersects(geometry);

        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean intersects_envelope(Geometry geometry) {
        try {
            Envelope boxEnvelope = new Envelope(northWest.getLongitude(), southEast.getLongitude(), southEast.getLatitude(), northWest.getLatitude());
            boxEnvelope = JTS.transform(boxEnvelope, TRANSFORM);
            Envelope geomEnvelope = geometry.getEnvelopeInternal();
            return boxEnvelope.intersects(geomEnvelope);

        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }

    public Geometry transform() {
        try {
            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
            Polygon box = geometryBuilder.box(northWest.getLongitude(), southEast.getLatitude(), southEast.getLongitude(), northWest.getLatitude());

            return JTS.transform(box, TRANSFORM);

        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }
}
