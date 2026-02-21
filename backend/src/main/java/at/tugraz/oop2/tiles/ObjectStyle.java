package at.tugraz.oop2.tiles;

import at.tugraz.oop2.wrapper.OsmObject;

import java.awt.Color;
import java.util.Map;


public final class ObjectStyle {

    private ObjectStyle() {
    }

    // correct order of layers
    public enum Layer {
        L1_MOTORWAY(1),
        L2_TRUNK(2),
        L3_PRIMARY(3),
        L4_SECONDARY(4),
        L5_ROAD(5),

        L6_FOREST(6),
        L7_RESIDENTIAL(7),
        L8_VINEYARD(8),
        L9_GRASS(9),
        L10_RAILWAY(10),
        L11_WATER(11);

        public final int order;

        Layer(int order) {
            this.order = order;
        }
    }

    // style info
    public record DrawSpec(Layer layer, Color color, float strokeWidth, boolean fillPolygons) {
    }

    // styles for all layers
    public static final DrawSpec SPEC_MOTORWAY = new DrawSpec(Layer.L1_MOTORWAY, new Color(255, 0, 0), 3.0f, false);
    public static final DrawSpec SPEC_TRUNK = new DrawSpec(Layer.L2_TRUNK, new Color(255, 140, 0), 2.0f, false);
    public static final DrawSpec SPEC_PRIMARY = new DrawSpec(Layer.L3_PRIMARY, new Color(255, 165, 0), 2.0f, false);
    public static final DrawSpec SPEC_SECONDARY = new DrawSpec(Layer.L4_SECONDARY, new Color(255, 255, 0), 2.0f, false);
    public static final DrawSpec SPEC_ROAD = new DrawSpec(Layer.L5_ROAD, new Color(128, 128, 128), 2.0f, false);

    public static final DrawSpec SPEC_FOREST = new DrawSpec(Layer.L6_FOREST, new Color(173, 209, 158), 1.0f, true);
    public static final DrawSpec SPEC_RESIDENTIAL = new DrawSpec(Layer.L7_RESIDENTIAL, new Color(223, 233, 233), 1.0f, true);
    public static final DrawSpec SPEC_VINEYARD = new DrawSpec(Layer.L8_VINEYARD, new Color(172, 224, 161), 1.0f, true);
    public static final DrawSpec SPEC_GRASS = new DrawSpec(Layer.L9_GRASS, new Color(205, 235, 176), 1.0f, true);
    public static final DrawSpec SPEC_RAILWAY = new DrawSpec(Layer.L10_RAILWAY, new Color(235, 219, 233), 1.0f, true);

    public static final DrawSpec SPEC_WATER = new DrawSpec(Layer.L11_WATER, new Color(0, 128, 255), 1.0f, true);

    // describe how to draw a specific object
    public static DrawSpec describe(OsmObject o) {

        Map<String, String> tags = o.getTags();

        String hw = tags.get("highway");
        if (hw != null) {
            return switch (hw) {
                case "motorway" -> SPEC_MOTORWAY;
                case "trunk" -> SPEC_TRUNK;
                case "primary" -> SPEC_PRIMARY;
                case "secondary" -> SPEC_SECONDARY;
                default -> SPEC_ROAD; // applies to all entities tagged with highway
            };
        }

        String landuse = tags.get("landuse");
        if (landuse != null) {
            return switch (landuse) {
                case "forest" -> SPEC_FOREST;
                //  case "residential" -> SPEC_RESIDENTIAL;
                case "vineyard" -> SPEC_VINEYARD;
                case "grass" -> SPEC_GRASS;
                case "railway" -> SPEC_RAILWAY;
                default -> null;
            };
        }

        if (tags.containsKey("water")) return SPEC_WATER;

        return null;
    }

    // maplogger layer output
    public static String layerToApiName(Layer l) {
        return switch (l) {
            case L1_MOTORWAY -> "motorway";
            case L2_TRUNK -> "trunk";
            case L3_PRIMARY -> "primary";
            case L4_SECONDARY -> "secondary";
            case L5_ROAD -> "road";

            case L6_FOREST -> "forest";
            case L7_RESIDENTIAL -> "residential";
            case L8_VINEYARD -> "vineyard";
            case L9_GRASS -> "grass";
            case L10_RAILWAY -> "railway";
            case L11_WATER -> "water";
        };
    }

    public static Layer apiNameToLayer(String s) {
        if (s == null) return null;
        s = s.trim().toLowerCase(java.util.Locale.ROOT);
        if (s.isEmpty()) return null;

        return switch (s) {
            case "trunk" -> Layer.L2_TRUNK;
            case "primary" -> Layer.L3_PRIMARY;
            case "secondary" -> Layer.L4_SECONDARY;
            case "road" -> Layer.L5_ROAD;

            case "forest" -> Layer.L6_FOREST;
            case "residential" -> Layer.L7_RESIDENTIAL;
            case "vineyard" -> Layer.L8_VINEYARD;
            case "grass" -> Layer.L9_GRASS;
            case "railway" -> Layer.L10_RAILWAY;
            case "water" -> Layer.L11_WATER;

            default -> Layer.L1_MOTORWAY;
        };
    }
}
