package at.tugraz.oop2.dal;

import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.geo.Circle;
import at.tugraz.oop2.mock.OsmData;
import at.tugraz.oop2.mock.OsmWay;
import at.tugraz.oop2.wrapper.OsmObject;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static at.tugraz.oop2.dal.Utilities.isValidAmenity;
import static at.tugraz.oop2.utils.Utilities.throwIf;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 30.11.2025 10:38
 */
public class DataAccessor {
    private static DataAccessor instance;

    private List<OsmObject> amenitiesCached = new ArrayList<>();

    private Map<Long, OsmObject> osmObjects = new HashMap<>(); // hashMap to store all osm Obj initialized in init func
    private Map<Long, AmenityData> reviewMap = new HashMap<>();  // amenity ids <-> max id, reviews

    /**
     * Retrieve the singleton
     * @return the singleton
     */
    public static DataAccessor getInstance() {
        if (instance == null) {
            instance = new DataAccessor();
        }
        return instance;
    }

    public void init(OsmData osmData) {
        osmObjects.putAll(osmData.getNodes().entrySet().parallelStream()
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), OsmObject.from(e.getValue())))
                .collect(Collectors.toMap(AbstractMap.SimpleEntry::getKey, AbstractMap.SimpleEntry::getValue)));
        osmObjects.putAll(osmData.getWays().entrySet().parallelStream()
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), OsmObject.from(e.getValue(), osmData)))
                .collect(Collectors.toMap(AbstractMap.SimpleEntry::getKey, AbstractMap.SimpleEntry::getValue)));
        osmObjects.putAll(osmData.getRelations().entrySet().parallelStream()
                .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), OsmObject.from(e.getValue(), osmData)))
                .collect(Collectors.toMap(AbstractMap.SimpleEntry::getKey, AbstractMap.SimpleEntry::getValue)));

        amenitiesCached = osmObjects.values().parallelStream()
                .filter(n -> n.getTags() != null)
                .filter(n -> n.getTags().get("highway") == null)
                .filter(n -> n.getTags().get("amenity") != null)
                /*.filter(n -> isValidAmenity(n.getTags().get("amenity")))*/
                .toList();
    }

    /**
     * Gets and validates the OSM node with the provided amenity id
     * @param osmData OSM data
     * @param id amenity id
     * @param validateType whether to validate amenity type
     * @throws NotFoundException if there's no such node
     * @throws InvalidArgumentException if the node doesn't conform to an amenity
     * @return the OSM node which has been verified to be an amenity
     */
    public OsmObject getAmenity(long id, boolean validateType) throws InvalidArgumentException, NotFoundException {
        throwIf(id <= 0, () -> new InvalidArgumentException("ID must be greater than 0"));

        OsmObject object = osmObjects.get(id);
        throwIf(object == null, () -> new NotFoundException(String.format("No object with id %d found", id)));

        Map<String, String> tags = object.getTags();
        throwIf(tags == null, () -> new InvalidArgumentException("Node hasn't initialized tags"));

        String highway = tags.get("highway");
        throwIf(highway != null, () -> new InvalidArgumentException("Object is a road"));

        String amenity = tags.get("amenity");
        throwIf(amenity == null, () -> new NotFoundException("Object is neither road nor amenity"));
        throwIf(validateType && !isValidAmenity(amenity), () -> new InvalidArgumentException("Invalid amenity type"));

        return object;
    }

    public OsmObject getRoad(OsmData osmData, long id) throws InvalidArgumentException, NotFoundException {
        throwIf(id <= 0, () -> new InvalidArgumentException("ID must be greater than 0"));

        OsmWay way = osmData.getWays().get(id);
        throwIf(way == null, () -> new NotFoundException(String.format("No object with id %d found", id)));

        Map<String, String> tags = way.getTags();
        throwIf(tags == null, () -> new InvalidArgumentException("Object hasn't initialized tags"));

        String highway = tags.get("highway");
        throwIf(highway == null, () -> new InvalidArgumentException("Object has no highway tag"));

        return osmObjects.get(id);
    }

    public void addReview(long amenityId, ReviewData reviewData) throws InvalidArgumentException, NotFoundException {
        getAmenity(amenityId, true);
        AmenityData amenityData = reviewMap.computeIfAbsent(amenityId, key -> new AmenityData());

        reviewData.setId(amenityData.getNextId());
        amenityData.setNextId(amenityData.getNextId() + 1);
        amenityData.getReviews().add(reviewData);
    }

    public List<ReviewData> getReview(long amenityId) throws InvalidArgumentException, NotFoundException {
        OsmObject object = getAmenity(amenityId, true);
        return reviewMap.getOrDefault(object.getId(), new AmenityData()).getReviews().stream().toList();
    }

    /**
     * Replaces review entirely if found, else adds new comment
     * @param osmData
     * @param amenityId
     * @param reviewData
     * @return
     * @throws InvalidArgumentException
     * @throws NotFoundException
     */
    public boolean putReview(long amenityId, ReviewData reviewData) throws InvalidArgumentException, NotFoundException {
        OsmObject object = getAmenity(amenityId, true);
        AmenityData amenityData = reviewMap.computeIfAbsent(object.getId(), key -> new AmenityData());

        Optional<ReviewData> review = amenityData.getReviews().stream()
                .filter(r -> r.getId() == reviewData.getId())
                .findAny();

        if (review.isPresent()) {
            review.get().setId(reviewData.getId());
            review.get().setUsername(reviewData.getUsername());
            review.get().setComment(reviewData.getComment());
            review.get().setStars(reviewData.getStars());
            review.get().setDate(reviewData.getDate());
            return true;
        } else {
            throwIf(reviewData.getId() < amenityData.getNextId(), () -> new InvalidArgumentException("ID cannot be less than the next ID value"));
            amenityData.setNextId(reviewData.getId() + 1);
            amenityData.getReviews().add(reviewData);
            return false;
        }
    }

    public void deleteReview(long amenityId, long reviewId) throws InvalidArgumentException, NotFoundException {
        OsmObject object = getAmenity(amenityId, true);
        boolean wasRemoved = reviewMap.getOrDefault(object.getId(), new AmenityData()).getReviews().removeIf(r -> r.getId() == reviewId);
        throwIf(!wasRemoved, () -> new InvalidArgumentException("Review with id %d not found".formatted(reviewId)));
    }

    public void deleteReviews(long amenityId) throws InvalidArgumentException, NotFoundException {
        OsmObject object = getAmenity(amenityId, true);
        reviewMap.remove(object.getId());
    }

    public Stream<OsmObject> getAmenities() {
        return amenitiesCached.parallelStream();
    }

    public List<OsmObject> getAmenitiesInBoundingBox(BoundingBox box, String type) throws InvalidArgumentException {
        return amenitiesCached.parallelStream()
                .filter(n -> type.isEmpty() || type.equals(n.getTags().get("amenity")))
                .filter(n -> box.intersects(n.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }

    public List<OsmObject> getAmenitiesInCircle(Circle circle, String type) throws InvalidArgumentException {
        return amenitiesCached.parallelStream()
                .filter(n -> type.isEmpty() || type.equals(n.getTags().get("amenity")))
                .filter(n -> circle.intersects(n.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }

    public List<OsmObject> getRoadsInBoundingBox(OsmData osmData, BoundingBox box, String type) throws InvalidArgumentException {
        return osmData.getWays().values().parallelStream()
                .filter(w -> w.getTags() != null)
                .filter(w -> w.getTags().get("highway") != null)
                .filter(w -> type.isEmpty() || type.equals(w.getTags().get("highway")))
                .map(w -> osmObjects.get(w.getId()))
                .filter(w -> box.intersects(w.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }

    public List<OsmObject> getRoadsInCircle(OsmData osmData, Circle circle, String type) throws InvalidArgumentException {
        return osmData.getWays().values().parallelStream()
                .filter(w -> w.getTags() != null)
                .filter(w -> w.getTags().get("highway") != null)
                .filter(w -> type.isEmpty() || type.equals(w.getTags().get("highway")))
                .map(w -> osmObjects.get(w.getId()))
                .filter(w -> circle.intersects(w.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }

    public List<OsmObject> getTileObjectsInBoundingBox(BoundingBox box) {
        return osmObjects.values().stream()
                .filter(o -> o != null && o.getGeometry() != null)
                .filter(o -> {
                    var tags = o.getTags();
                    return tags != null && (
                            tags.containsKey("highway") ||
                                    tags.containsKey("landuse") ||
                                    tags.containsKey("water")
                    );
                })
                .filter(o -> box.intersects(o.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }

    public List<OsmObject> getObjectsInBoundingBox(BoundingBox box) {
        return osmObjects.values().stream()
                .filter(n -> n != null && n.getGeometry() != null && !n.getGeometry().isEmpty()
                        && n.getGeometry() instanceof Polygon || n.getGeometry() instanceof MultiPolygon)
                .filter(n -> n.getTags() != null)
                .filter(n -> n.getTags().containsKey("landuse"))
                .filter(n -> box.intersects_envelope(n.getGeometry()))
                .sorted(Comparator.comparing(OsmObject::getId))
                .toList();
    }
}
