package at.tugraz.oop2.geo;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.geotools.geometry.jts.GeometryBuilder;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.util.GeometricShapeFactory;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 10:19
 */
@Data
@AllArgsConstructor
public class Circle {
    private Coordinates center;
    private double radius;

    public Circle(double latitude, double longitude, double radius) {
        this.center = new Coordinates(latitude, longitude);
        this.radius = radius;
    }

    public static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();
    public static final GeometricShapeFactory GEOMETRIC_SHAPE_FACTORY = new GeometricShapeFactory();

    public static MathTransform TRANSFORM = null;

    public static final MathTransform EPSG4326_TO_EPSG31256_LON_LAT;
    public static final MathTransform EPSG4326_TO_EPSG31256_LAT_LON;
    public static final MathTransform EPSG31256_TO_EPSG4326_LAT_LON;
    public static final MathTransform EPSG31256_TO_EPSG4326_LON_LAT;

    public static final MathTransform EPSG31256_TO_EPSG3857;


    public static void setTransform(boolean isRanking) {
        TRANSFORM = isRanking ? EPSG4326_TO_EPSG31256_LON_LAT : EPSG4326_TO_EPSG31256_LAT_LON;
    }

    static {
        try {
            CoordinateReferenceSystem epsg4326LonLat = CRS.decode("EPSG:4326", true);
            CoordinateReferenceSystem epsg4326LatLon = CRS.decode("EPSG:4326", false);
            CoordinateReferenceSystem epsg31256 = CRS.decode("EPSG:31256");
            CoordinateReferenceSystem epsg3857 = CRS.decode("EPSG:3857");

            EPSG4326_TO_EPSG31256_LON_LAT = CRS.findMathTransform(epsg4326LonLat, epsg31256, true);
            EPSG4326_TO_EPSG31256_LAT_LON = CRS.findMathTransform(epsg4326LatLon, epsg31256, true);
            EPSG31256_TO_EPSG4326_LAT_LON = CRS.findMathTransform(epsg31256, epsg4326LatLon, true);
            EPSG31256_TO_EPSG4326_LON_LAT = CRS.findMathTransform(epsg31256, epsg4326LonLat, true);

            EPSG31256_TO_EPSG3857 = CRS.findMathTransform(epsg31256, epsg3857, true);
        } catch (FactoryException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean intersects(Geometry geometry) {
        try {
            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
            Point center = geometryBuilder.point(this.center.getLongitude(), this.center.getLatitude());
            Geometry centerGeometry = JTS.transform(center, TRANSFORM);

            return centerGeometry.distance(geometry) <= radius;
        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }
}
