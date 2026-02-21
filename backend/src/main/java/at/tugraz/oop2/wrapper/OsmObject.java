package at.tugraz.oop2.wrapper;

import at.tugraz.oop2.geo.Circle;
import at.tugraz.oop2.mock.OsmData;
import at.tugraz.oop2.mock.OsmNode;
import at.tugraz.oop2.mock.OsmRelation;
import at.tugraz.oop2.mock.OsmWay;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.geotools.geometry.jts.GeometryBuilder;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.operation.linemerge.LineMerger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static at.tugraz.oop2.geo.Circle.GEOMETRY_FACTORY;
import static at.tugraz.oop2.geo.Circle.TRANSFORM;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 11.12.2025 21:26
 */
@Data
@AllArgsConstructor
public class OsmObject {

    private long id;
    private Geometry geometry;
    private Map<String, String> tags;

    public static OsmObject from(OsmNode node) {
        Circle.setTransform(true);

        try {
            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
            Point point = geometryBuilder.point(node.getLon(), node.getLat());
            Geometry pointGeometry = JTS.transform(point, TRANSFORM);

            return new OsmObject(node.getId(), pointGeometry, node.getTags());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static OsmObject from(OsmWay way, OsmData osmData) {
        Circle.setTransform(true);

        try {
            /*if (way.getNodeRefs().isEmpty()) {
                GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
                return new OsmObject(way.getId(), geometryBuilder.multiPolygon(new Polygon[0]), way.getTags());
            } else */
            if (way.getNodeRefs().size() == 1) {
                OsmNode node = osmData.getNodes().get(way.getNodeRefs().get(0));

                GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
                Point point = geometryBuilder.point(node.getLon(), node.getLat());
                Geometry pointGeometry = JTS.transform(point, TRANSFORM);

                return new OsmObject(node.getId(), pointGeometry, node.getTags());
            } else {
                Coordinate[] coords = way.getNodeRefs().parallelStream()
                        .map(id -> osmData.getNodes().get(id))
                        .map(p -> new Coordinate(p.getLon(), p.getLat()))
                        .toArray(Coordinate[]::new);

                LineString line = GEOMETRY_FACTORY.createLineString(coords);

                GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
                Geometry lineGeometry = JTS.transform(line, TRANSFORM);

                return new OsmObject(way.getId(), lineGeometry, way.getTags());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static OsmObject from(OsmRelation relation, OsmData osmData) {
        try {
            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
            if (relation.getTags().getOrDefault("type", "").equals("multipolygon")) {
                List<Geometry> outers = new ArrayList<>();
                List<Geometry> inners = new ArrayList<>();

                for (var member : relation.getMembers()) {
                    Geometry geometry;
                    switch (member.getType()) {
                        case "relation" -> {
                            OsmRelation r = osmData.getRelations().get(member.getRef());
                            if (r == null) continue;
                            geometry = OsmObject.from(r, osmData).getGeometry();
                        }
                        case "way" -> {
                            OsmWay w = osmData.getWays().get(member.getRef());
                            if (w == null) continue;
                            geometry = OsmObject.from(w, osmData).getGeometry();
                        }
                        default -> throw new RuntimeException("Unknown member type: " + member.getType());
                    }

                    switch (member.getRole()) {
                        case "outer" -> outers.add(geometry);
                        case "inner" -> inners.add(geometry);
                    }
                }

                LineMerger lineMerger = new LineMerger();
                lineMerger.add(outers);
                Collection<LineString> mergedOuters = lineMerger.getMergedLineStrings();

                lineMerger = new LineMerger();
                lineMerger.add(inners);
                Collection<LineString> mergedInners = lineMerger.getMergedLineStrings();

                List<Polygon> polygons = new ArrayList<>();
                for (LineString ls : mergedOuters) {
                    LinearRing outer = GEOMETRY_FACTORY.createLinearRing(ls.getCoordinateSequence());
                    polygons.add(GEOMETRY_FACTORY.createPolygon(outer));
                }

                MultiPolygon multiPolygon =
                        GEOMETRY_FACTORY.createMultiPolygon(polygons.toArray(new Polygon[0]));

//                GeometryCollection geometryCollection =
//                        GEOMETRY_FACTORY.createGeometryCollection(new Geometry[]{multiPolygon});

                return new OsmObject(relation.getId(), multiPolygon, relation.getTags());
            }

            List<Geometry> geometries = new ArrayList<>();
            for (OsmRelation.Member member : relation.getMembers()) {
                if (!"outline".equals(member.getRole())) continue;

                Geometry geometry;
                switch (member.getType()) {
                    case "relation" -> {
                        OsmRelation r = osmData.getRelations().get(member.getRef());
                        if (r == null) continue;
                        geometry = OsmObject.from(r, osmData).getGeometry();
                    }
                    case "way" -> {
                        OsmWay w = osmData.getWays().get(member.getRef());
                        if (w == null) continue;
                        geometry = OsmObject.from(w, osmData).getGeometry();
                    }
                    default -> throw new RuntimeException("Unknown member type: " + member.getType());
                }
                geometries.add(geometry);
            }

            GeometryCollection geometryCollection =
                    geometryBuilder.geometryCollection(geometries.toArray(new Geometry[0]));

            return new OsmObject(relation.getId(), geometryCollection, relation.getTags());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
