package at.tugraz.oop2;

import at.tugraz.oop2.dal.InvalidArgumentException;
import at.tugraz.oop2.dal.NotFoundException;
import at.tugraz.oop2.mock.OsmData;
import at.tugraz.oop2.mock.OsmNode;
import at.tugraz.oop2.mock.OsmWay;
import at.tugraz.oop2.pojos.Edge;
import at.tugraz.oop2.wrapper.OsmObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.operation.TransformException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static at.tugraz.oop2.geo.Circle.EPSG4326_TO_EPSG31256_LON_LAT;

import static at.tugraz.oop2.utils.Utilities.throwIf;

@Getter
@RequiredArgsConstructor
public class RouteGraph {
    private final OsmData data;
    private final Map<Long, OsmNode> junctions = new HashMap<>(); // not transformed
    private final List<Point> vertices = new ArrayList<>(); // transformed
    private final List<Edge> edges = new ArrayList<>(); // transformed
    private final List<LineString> lineStrings = new ArrayList<>(); // transformed
    private final Map<Long, List<Edge>> adjacencyMap = new HashMap<>(); // transformed

    public void buildGraph() {
        // Vertices
        for (Map.Entry<Long, OsmWay> way_entry : data.getHighways().entrySet()) {
            OsmWay way = way_entry.getValue();

            // first and last node of a way -> junction
            OsmNode first_node = data.getNodes().get(way.getNodeRefs().get(0));
            OsmNode last_node = data.getNodes().get(way.getNodeRefs().get(way.getNodeRefs().size() - 1));

            junctions.put(first_node.getId(), first_node);
            junctions.put(last_node.getId(), last_node);

            Coordinate coord1 = new Coordinate(first_node.getLon(), first_node.getLat());
            Coordinate coord2 = new Coordinate(last_node.getLon(), last_node.getLat());

            Point point1 = GeometryFactory.createPointFromInternalCoord(coord1, OsmObject.from(first_node).getGeometry());
            Point point2 = GeometryFactory.createPointFromInternalCoord(coord2, OsmObject.from(last_node).getGeometry());

            try {
                vertices.add((Point) JTS.transform(point1, EPSG4326_TO_EPSG31256_LON_LAT));
                vertices.add((Point) JTS.transform(point2, EPSG4326_TO_EPSG31256_LON_LAT));
            } catch (TransformException e) {
                throw new RuntimeException(e);
            }

            // Edges
            // go through every highway, for each go through every child node and store coords
            List<Long> nodeRefs = way.getNodeRefs();
            if (nodeRefs.size() < 2) {
                continue;
            }

            List<Coordinate> coords = new ArrayList<>();
            GeometryFactory geometryFactory = new GeometryFactory();
            for (Long ref : nodeRefs) {
                OsmNode node = data.getNodes().get(ref);
                Coordinate coord = new Coordinate(node.getLon(), node.getLat());
                Point point = GeometryFactory.createPointFromInternalCoord(coord, OsmObject.from(node).getGeometry());

                // transform coords from each child node and store
                try {
                    coords.add(JTS.transform(point, EPSG4326_TO_EPSG31256_LON_LAT).getCoordinate());
                } catch (TransformException e) {
                    throw new RuntimeException(e);
                }
            }

            Coordinate[] coords_array = coords.toArray(new Coordinate[0]);
            LineString lineString = geometryFactory.createLineString(coords_array);

            lineStrings.add(lineString);
            edges.add(new Edge(first_node.getId(), last_node.getId(), way.getId(), lineString, way.getTags()));

            // reverse road and add to edge for both ways
            Coordinate[] original_coords = lineString.getCoordinates();
            Coordinate[] reversed_coords = new Coordinate[original_coords.length];

            for (int i = 0; i < original_coords.length; i++) {
                reversed_coords[i] = original_coords[original_coords.length - i - 1];
            }

            LineString lineString2 = geometryFactory.createLineString(reversed_coords);
            lineStrings.add(lineString2);
            edges.add(new Edge(last_node.getId(), first_node.getId(), way.getId(), lineString2, way.getTags()));
        }

        // add all edges to adjacency map, both ways
        for (Edge e : edges) {
            adjacencyMap.computeIfAbsent(e.getStartId(), k -> new ArrayList<>()).add(e);
            adjacencyMap.computeIfAbsent(e.getEndId(), k -> new ArrayList<>());
        }
    }

    public OsmNode getVertex(Long id) throws InvalidArgumentException, NotFoundException {
        throwIf(id <= 0, () -> new InvalidArgumentException("ID must be greater than 0"));

        OsmNode node;
        throwIf((node = junctions.get(id)) == null, () -> new NotFoundException(String.format("No object with id %d found", id)));

        return node;
    }

    public double getEdgeSpeed(Edge e) {
        // km/h
        double speed = 30;

        String maxSpeed = e.getTags().get("maxspeed");

        if (maxSpeed != null) {
            String[] split = maxSpeed.split(";");
            try {
                speed = Double.parseDouble(split[0]);
            } catch (NumberFormatException ignored) {}
        }

        return speed;
    }

    public double getEdgeWeight(Edge e, String weighting) {
        if (weighting.equals("time")) {
            // convert km/h to m/s
            return e.getGeometry().getLength() / (getEdgeSpeed(e) * 1000 / 60) ;
        }
        return e.getGeometry().getLength();
    }
}


