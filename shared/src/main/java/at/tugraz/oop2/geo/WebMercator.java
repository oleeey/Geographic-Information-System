package at.tugraz.oop2.geo;

public final class WebMercator {

    // epsg:3857 sphere radius
    public static final double R = 6378137.0;

    // maximum latitude epsg:3857 can handle
    public static final double MAX_LAT = 85.05112878;

    private WebMercator() {
    }

    /**
     * convert longitude to epsg:3857
     */
    public static double lonToX(double lonDeg) {
        return R * Math.toRadians(lonDeg);
    }

    /**
     * convert latitude to epsg:3857
     */
    public static double latToY(double latDeg) {
        latDeg = clamp(latDeg, -MAX_LAT, MAX_LAT);
        double latRad = Math.toRadians(latDeg);
        return R * Math.log(Math.tan(Math.PI / 4.0 + latRad / 2.0));
    }

    /**
     * compute bbox from x,y,z to epsg:4326
     *
     * @param x
     * @param y
     * @param z
     * @param pad padding by 10 % in each direction for a lookup bbox
     * @return BoundingBox object
     */
    public static BoundingBox tileQueryToBbox(int x, int y, int z, double pad) {
        double n = Math.pow(2.0, z);

        // extend tile coordinates by pad tiles each side
        double xMin = x - pad;
        double xMax = (x + 1) + pad;

        double yMin = y - pad;         // north side in tile coords
        double yMax = (y + 1) + pad;   // south side in tile coords

        // lon = x / 2^z * 360 - 180
        double west = (xMin / n) * 360.0 - 180.0;
        double east = (xMax / n) * 360.0 - 180.0;

        // lat = atan( sinh( π - y/2^z * 2π ) ) * 180/π
        double latNorthRad = Math.atan(Math.sinh(Math.PI - (yMin / n) * 2.0 * Math.PI));
        double latSouthRad = Math.atan(Math.sinh(Math.PI - (yMax / n) * 2.0 * Math.PI));

        double north = Math.toDegrees(latNorthRad);
        double south = Math.toDegrees(latSouthRad);

        return new BoundingBox(west, north, east, south);
    }

    /**
     * convert a bbox in EPSG:4326 to EPSG:3857
     */
    public static double[] bbox4326To3857Bounds(BoundingBox bbox4326) {
        double west = bbox4326.getNorthWest().getLongitude();
        double east = bbox4326.getSouthEast().getLongitude();
        double north = bbox4326.getNorthWest().getLatitude();
        double south = bbox4326.getSouthEast().getLatitude();

        double minX = lonToX(west);
        double maxX = lonToX(east);
        double minY = latToY(south);
        double maxY = latToY(north);

        if (minX > maxX) {
            double t = minX;
            minX = maxX;
            maxX = t;
        }
        if (minY > maxY) {
            double t = minY;
            minY = maxY;
            maxY = t;
        }

        return new double[]{minX, maxX, minY, maxY};
    }

    /**
     * clamps a value to the inclusive range [min, max]
     *
     * @param v   the value to clamp
     * @param min the minimum value
     * @param max the maximum value
     * @return v if it is within [min, max], otherwise min or max
     */
    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
