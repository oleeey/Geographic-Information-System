package at.tugraz.oop2.tiles;

import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.geo.WebMercator;
import lombok.Getter;


@Getter
public final class TileViewport {

    private final int size; // tile size in pixels

    // bounds in EPSG:3857
    private final double minX;
    private final double maxX;
    private final double minY;
    private final double maxY;

    // pixels per meter
    private final double scaleX;
    private final double scaleY;

    // create viewpoer from EPSG:3857 bounds
    public TileViewport(int tileSize, double minX, double maxX, double minY, double maxY) {

        // swap if reversed
        double aMinX = minX, aMaxX = maxX;
        double aMinY = minY, aMaxY = maxY;
        if (aMinX > aMaxX) {
            double t = aMinX;
            aMinX = aMaxX;
            aMaxX = t;
        }
        if (aMinY > aMaxY) {
            double t = aMinY;
            aMinY = aMaxY;
            aMaxY = t;
        }

        this.size = tileSize;
        this.minX = aMinX;
        this.maxX = aMaxX;
        this.minY = aMinY;
        this.maxY = aMaxY;

        double w = (this.maxX - this.minX);
        double h = (this.maxY - this.minY);

        this.scaleX = (w == 0.0) ? 0.0 : (tileSize - 1) / w;
        this.scaleY = (h == 0.0) ? 0.0 : (tileSize - 1) / h;
    }

    // viewport from bbox in EPSG:4326
    public static TileViewport fromBbox4326(BoundingBox bbox4326, int tileSize) {
        double[] b = WebMercator.bbox4326To3857Bounds(bbox4326);
        return new TileViewport(tileSize, b[0], b[1], b[2], b[3]);
    }

    // EPSG:3857 to x in pixels
    public double px(double x3857) {
        return (x3857 - minX) * scaleX;
    }

    // EPSG:3857 to y in pixels
    public double py(double y3857) {
        return (maxY - y3857) * scaleY;
    }
}
