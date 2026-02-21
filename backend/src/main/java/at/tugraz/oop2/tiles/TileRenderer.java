package at.tugraz.oop2.tiles;

import at.tugraz.oop2.dal.InvalidArgumentException;
import at.tugraz.oop2.geo.*;

import javax.imageio.ImageIO;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.List;

import at.tugraz.oop2.wrapper.OsmObject;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

/**
 * renders a PNG tile from OSM objects in EPSG:31256
 * 1. build a sorted draw list
 * 2. transform coordinates EPSG:31256 -> EPSG:3857.
 * 3. map EPSG:3857 coordinates to pixels using TileViewport
 * 4. draw geometries in layer order
 */
public final class TileRenderer {

    private TileRenderer() {
    }

    private record DrawItem(OsmObject obj, Geometry geom31256, ObjectStyle.DrawSpec spec) {
    }

    private static final int TILE_SIZE = 512; // tile of 512x512 px

    // returns ordered list of layers that would be rendered
    public static List<String> getDrawnLayers(List<OsmObject> objects31256) {
        List<DrawItem> items = buildDrawItems(objects31256);
        if (items.isEmpty()) return List.of();

        EnumSet<ObjectStyle.Layer> present = EnumSet.noneOf(ObjectStyle.Layer.class);
        for (DrawItem it : items) {
            present.add(it.spec.layer());
        }

        return present.stream()
                .sorted(Comparator.comparingInt(l -> l.order))
                .map(ObjectStyle::layerToApiName)
                .toList();
    }

    // returns ids of objects that will be rendered
    public static List<Long> getDrawnObjectIds(List<OsmObject> objects31256) {
        List<DrawItem> items = buildDrawItems(objects31256);
        if (items.isEmpty()) return List.of();

        Set<Long> ids = new LinkedHashSet<>();
        for (DrawItem it : items) {
            ids.add(it.obj.getId());
        }
        return List.copyOf(ids);
    }

    public static BufferedImage renderTile(BoundingBox bbox4326, String layer, List<OsmObject> objects31256) throws Exception {
        TileViewport vp = TileViewport.fromBbox4326(bbox4326, TILE_SIZE);

        int maxOrder = resolveMaxOrder(layer);

        BufferedImage img = new BufferedImage(TILE_SIZE, TILE_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        try {
            g2d.setRenderingHints(Map.of(
                    RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
                    RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON,
                    RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY
            ));
            g2d.setClip(0, 0, TILE_SIZE, TILE_SIZE);

            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, TILE_SIZE, TILE_SIZE);

            List<DrawItem> items = buildDrawItems(objects31256);
            for (DrawItem it : items) {
                if (it.spec.layer().order <= maxOrder) {
                    drawWithSpec(g2d, it.geom31256, it.spec, vp);
                }
            }
        } finally {
            g2d.dispose();
        }

        return img;
    }

    // HELPER: build and sort draw list one
    private static List<DrawItem> buildDrawItems(List<OsmObject> objects31256) {
        if (objects31256 == null || objects31256.isEmpty()) return List.of();

        List<DrawItem> items = new ArrayList<>(objects31256.size());
        for (OsmObject o : objects31256) {
            if (o == null) continue;

            Geometry g = o.getGeometry();
            if (g == null || g.isEmpty()) continue;

            ObjectStyle.DrawSpec spec = ObjectStyle.describe(o);
            if (spec == null) continue;

            items.add(new DrawItem(o, g, spec));
        }

        items.sort(Comparator.comparingInt(a -> a.spec.layer().order));
        return items;
    }

    // -----------------------------------------------------------------------------------------------------------------
    // DRAWING ---------------------------------------------------------------------------------------------------------
    // -----------------------------------------------------------------------------------------------------------------

    // apply drawing style
    private static void drawWithSpec(Graphics2D g, Geometry geom31256, ObjectStyle.DrawSpec spec, TileViewport vp) {
        g.setColor(spec.color());
        g.setStroke(new BasicStroke(spec.strokeWidth(), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        drawGeometry31256(g, geom31256, spec, vp);
    }

    // based on geometry type call corresponding draw functions
    private static void drawGeometry31256(Graphics2D g, Geometry geom, ObjectStyle.DrawSpec spec, TileViewport vp) {
        if (geom == null || geom.isEmpty()) return;

        if (geom instanceof Point pt) {
            drawPoint31256(g, pt, vp, 1);
        } else if (geom instanceof LineString ls) {
            drawLineString31256(g, ls, vp);
        } else if (geom instanceof Polygon pol) {
            fillPolygon31256(g, pol, vp);
        } else if (geom instanceof GeometryCollection gc) {
            for (int i = 0; i < gc.getNumGeometries(); i++) {
                drawGeometry31256(g, gc.getGeometryN(i), spec, vp);
            }
        }
    }

    // get coordinate c. decide if swap necessay, project to epsg:3857, convert to pixels
    private static void drawPoint31256(Graphics2D g, Point pt, TileViewport vp, int radius) {
        Coordinate c = pt.getCoordinate();
        boolean swap = chooseSwapFor31256(c.x, c.y, vp);

        double[] p = to3857(c.x, c.y, swap);
        if (!isFinitePoint(p)) return;

        int px = (int) Math.round(vp.px(p[0]));
        int py = (int) Math.round(vp.py(p[1]));

        int r = Math.max(1, radius);
        g.fillOval(px - r, py - r, 2 * r, 2 * r);
    }

    // get coordinates list, descide on swap, draw line path
    private static void drawLineString31256(Graphics2D g, LineString line, TileViewport vp) {
        Coordinate[] coords = line.getCoordinates();
        if (coords == null || coords.length < 2) return;

        boolean swap = chooseSwapFor31256(coords[0].x, coords[0].y, vp);

        Path2D.Double path = new Path2D.Double();
        boolean started = false;

        for (int i = 0; i < coords.length; i++) {
            double[] p = to3857(coords[i].x, coords[i].y, swap);
            if (!isFinitePoint(p)) continue;

            double x = vp.px(p[0]);
            double y = vp.py(p[1]);

            if (!started) {
                path.moveTo(x, y);
                started = true;
            } else {
                path.lineTo(x, y);
            }
        }

        if (!started) return;

        boolean closed = line.isClosed()
                || (coords.length >= 2 && coords[0].equals2D(coords[coords.length - 1]));

        if (closed) {
            path.closePath();
            g.fill(path);   // fill interior
            g.draw(path);
        } else {
            g.draw(path);
        }
    }

    private static void fillPolygon31256(Graphics2D g, Polygon poly, TileViewport vp) {
        if (g == null || poly == null || vp == null) return;
        if (poly.isEmpty()) return;

        // Need at least one coordinate to decide axis swap
        LineString exterior = poly.getExteriorRing();
        if (exterior == null || exterior.isEmpty() || exterior.getNumPoints() == 0) return;

        Coordinate c0 = exterior.getCoordinateN(0);
        boolean swap = chooseSwapFor31256(c0.x, c0.y, vp);

        /*
            when we fill a shape in java, Java2D must desice which pixels are inside / outside
            Path2D.WIND_EVEN_ODD implements the even-odd rule:
                if number of crossings is ODD -> the pixel is considered INSIDE
                if EVEn -> OOUTSIDE

                for polygons wth holes this gives us outside inside state of the object
                so inner rings will be holes
         */
        Path2D.Double path = new Path2D.Double(Path2D.WIND_EVEN_ODD);

        // outer ring
        if (!appendRing(path, exterior.getCoordinates(), swap, vp)) return;

        // inner rings
        int holeCount = poly.getNumInteriorRing();
        for (int i = 0; i < holeCount; i++) {
            LineString hole = poly.getInteriorRingN(i);
            if (hole == null || hole.isEmpty()) continue;
            appendRing(path, hole.getCoordinates(), swap, vp);
        }

        g.fill(path);
    }

    // convert polygon ring into pixels and append to path2D
    private static boolean appendRing(Path2D.Double path, Coordinate[] ring, boolean swap, TileViewport vp) {
        if (ring == null || ring.length < 2) return false;

        double[] p0 = to3857(ring[0].x, ring[0].y, swap);
        if (!isFinitePoint(p0)) return false;

        path.moveTo(vp.px(p0[0]), vp.py(p0[1]));
        for (int i = 1; i < ring.length; i++) {
            double[] p = to3857(ring[i].x, ring[i].y, swap);
            if (!isFinitePoint(p)) continue;
            path.lineTo(vp.px(p[0]), vp.py(p[1]));
        }
        path.closePath();
        return true;
    }

    // -----------------------------------------------------------------------------------------------------------------
    // AXIS SWAP -------------------------------------------------------------------------------------------------------
    // -----------------------------------------------------------------------------------------------------------------

    /*
        xy coords can be swaped due to TRANSFORM in Circle class. so we need to handle that here.
        we check if coords are as (x,y) or (y,x) and check which point is closer to viewport in epsg:3857
     */
    private static boolean chooseSwapFor31256(double x, double y, TileViewport vp) {
        double[] a = to3857(x, y, false);
        double[] b = to3857(x, y, true);

        double da = isFinitePoint(a)
                ? distOutside(a[0], a[1], vp.getMinX(), vp.getMaxX(), vp.getMinY(), vp.getMaxY())
                : Double.POSITIVE_INFINITY;

        double db = isFinitePoint(b)
                ? distOutside(b[0], b[1], vp.getMinX(), vp.getMaxX(), vp.getMinY(), vp.getMaxY())
                : Double.POSITIVE_INFINITY;

        return db < da;
    }

    // compute the squared distance of a point from viewport, or 0 if the point is inside it.
    private static double distOutside(double x, double y, double minX, double maxX, double minY, double maxY) {
        double dx = 0;
        if (x < minX) dx = (minX - x);
        else if (x > maxX) dx = (x - maxX);

        double dy = 0;
        if (y < minY) dy = (minY - y);
        else if (y > maxY) dy = (y - maxY);

        return dx * dx + dy * dy;
    }

    //  EPSG:31256 coordinate to EPSG:3857
    private static double[] to3857(double x, double y, boolean swap31256Axis) {
        try {
            double[] src = new double[2];
            double[] dst = new double[2];

            src[0] = swap31256Axis ? y : x;
            src[1] = swap31256Axis ? x : y;

            Circle.EPSG31256_TO_EPSG3857.transform(src, 0, dst, 0, 1);
            return dst;
        } catch (Exception e) {
            return new double[]{Double.NaN, Double.NaN};
        }
    }

    private static boolean isFinitePoint(double[] p) {
        return p != null && p.length >= 2 && Double.isFinite(p[0]) && Double.isFinite(p[1]);
    }

    // HELPER: resolve layer order
    private static int resolveMaxOrder(String layer) {
        if (layer == null || layer.isBlank()) {
            return ObjectStyle.Layer.L1_MOTORWAY.order; // default: motorway
        }
        ObjectStyle.Layer l = ObjectStyle.apiNameToLayer(layer);
        return l.order;
    }

}
