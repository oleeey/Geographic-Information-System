package at.tugraz.oop2.heatmap;

import at.tugraz.oop2.dal.DataAccessor;
import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.wrapper.OsmObject;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Maxim (c) 2026 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 11.01.2026 00:33
 */
public class HeatmapCellWorker implements Callable<Color> {
    private BoundingBox box;
    private List<OsmObject> amenities;
    private int maxScaling;

    public static final Color LOW_COLOR = new Color(0, 0, 255);
    public static final Color HIGH_COLOR = new Color(255, 0, 0);

    public HeatmapCellWorker(BoundingBox box, List<OsmObject> amenities, int maxScaling) {
        this.box = box;
        this.amenities = amenities;
        this.maxScaling = maxScaling;
    }

    @Override
    public Color call() throws Exception {
        long amenityCount = amenities.parallelStream()
                .filter(n -> box.intersects(n.getGeometry()))
                .count();

//        System.out.println("Amenities in cell: " + amenityCount);

        float density = (float) amenityCount / maxScaling;
        return Color.lerp(LOW_COLOR, HIGH_COLOR, density);
    }
}
