//package at.tugraz.oop2.xml;
//
//import at.tugraz.oop2.MapLogger;
//import lombok.extern.slf4j.Slf4j;
//
//import java.nio.file.Path;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
/// **
// * Maxim (c) 2025 - All Rights Reserved!
// * It is not permitted to distribute, copy,
// * create derivative works, or similar without
// * prior consent of the Author!
// * <p>
// * Author: Maxim
// * Created: 15.11.2025 20:49
// */
//@Slf4j
//public class MapSingleton {
//    private static MapSingleton instance;
//    private final List<OsmObject> objects = new ArrayList<>();
//
//    /**
//     * Gets the MapSingleton singleton
//     * @return singleton instance.
//     */
//    public static MapSingleton getInstance() {
//        if (instance == null) {
//            instance = new MapSingleton();
//        }
//        return instance;
//    }
//
//    /**
//     * Load an OSM-file into the MapSingleton
//     * @param path the Path to the OSM-file
//     */
//    public void load(Path path) {
//        long nodeCount = 0, wayCount = 0, relationCount = 0;
//        objects.clear();
//
//        // TODO: SAX parser
//        var nodes = List.of(
//                new Node(4938, 34.34, 43.123),
//                new Node(5465, 45.56, 65.563)
//        );
//        objects.addAll(nodes);
//        objects.add(new Way(5456, nodes, Map.of("type", "multipolygon")));
//        objects.add(new Relation(5748, nodes, Map.of("type", "bus")));
//
//        MapLogger.backendLoadFinished(nodeCount, wayCount, relationCount);
//    }
//}
