package at.tugraz.oop2;

import at.tugraz.oop2.OsmServiceProto.*;
import at.tugraz.oop2.dal.*;
import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.geo.Circle;
import at.tugraz.oop2.heatmap.Color;
import at.tugraz.oop2.heatmap.HeatmapCellWorker;
import at.tugraz.oop2.geo.WebMercator;
import at.tugraz.oop2.mock.OsmData;
import at.tugraz.oop2.mock.OsmNode;
import at.tugraz.oop2.pojos.Edge;
import at.tugraz.oop2.tiles.TileRenderer;
import at.tugraz.oop2.wrapper.OsmObject;
import com.google.protobuf.ByteString;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.geotools.geometry.jts.GeometryBuilder;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.locationtech.jts.precision.GeometryPrecisionReducer;
import org.opengis.referencing.operation.TransformException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.util.Comparator;
import java.util.Optional;

import static at.tugraz.oop2.geo.Circle.*;
import static at.tugraz.oop2.utils.Utilities.throwIf;


@RequiredArgsConstructor
public class OsmServiceImpl extends at.tugraz.oop2.OsmServiceGrpc.OsmServiceImplBase {
    private final OsmData data;
    private static final GeoJsonWriter WRITER = new GeoJsonWriter();
    private static final PrecisionModel PRECISION_MODEL = new PrecisionModel(1_000_000);
    private final RouteGraph routeGraph;

    private static Amenity toAmenityResponse(OsmObject object) {
        try {
            Geometry g = JTS.transform(object.getGeometry(), EPSG31256_TO_EPSG4326_LON_LAT);
            g = GeometryPrecisionReducer.reduce(g, PRECISION_MODEL);

            return Amenity.newBuilder()
                    .setId(object.getId())
                    .setName(object.getTags().getOrDefault("name", ""))
                    .setGeoJson(WRITER.write(g))
                    .putAllTags(object.getTags())
                    .setType(object.getTags().get("amenity"))
                    .build();
        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }

    private static Road toRoadResponse(OsmObject object, OsmData data) {
        try {
            Geometry g = JTS.transform(object.getGeometry(), EPSG31256_TO_EPSG4326_LON_LAT);
            g = GeometryPrecisionReducer.reduce(g, PRECISION_MODEL);

            return Road.newBuilder()
                    .setId(object.getId())
                    .setName(object.getTags().getOrDefault("name", ""))
                    .setGeoJson(WRITER.write(g))
                    .putAllTags(object.getTags())
                    .setType(object.getTags().get("highway"))
                    .addAllChildIds(data.getWays().get(object.getId()).getNodeRefs())
                    .build();
        } catch (TransformException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void getAmenityById(getAmenityByIdRequest request, StreamObserver<getAmenityByIdResponse> responseObserver) {
        OsmObject node;
        try {
            MapLogger.backendLogAmenityRequest((int) request.getId());
            node = DataAccessor.getInstance().getAmenity(request.getId(), false);
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        Amenity amenity = toAmenityResponse(node);

        getAmenityByIdResponse response = getAmenityByIdResponse.newBuilder()
                .setAmenity(amenity)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAmenitiesInBoundingBox(getAmenitiesInBoundingBoxRequest request, StreamObserver<getAmenityResponse> responseObserver) {
        //Circle.setTransform(false);  // switch source CRS to the right one

        try {
            MapLogger.backendLogAmenitiesRequest();

            List<OsmObject> amenities = DataAccessor.getInstance().getAmenitiesInBoundingBox(
                    new BoundingBox(request.getX0(), request.getY0(), request.getX1(), request.getY1()),
                    request.getType());

            getAmenityResponse response = getAmenityResponse.newBuilder()
                    .addAllAmenities(amenities.parallelStream()
                            .skip(request.getSkip())
                            .limit(request.getTake())
                            .map(OsmServiceImpl::toAmenityResponse)
                            .toList())
                    .setTotal(amenities.parallelStream().count())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getAmenitiesInCircle(getAmenitiesInCircleRequest request, StreamObserver<getAmenityResponse> responseObserver) {
        //Circle.setTransform(false);  // switch source CRS to the right one

        try {
            MapLogger.backendLogAmenitiesRequest();

            List<OsmObject> amenities = DataAccessor.getInstance().getAmenitiesInCircle(
                    new Circle(request.getY(), request.getX(), request.getRadius()),
                    request.getType());

            /*System.out.println(amenities.parallelStream()
                    .map(amenity -> {
                        try {
                            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
                            Point point = geometryBuilder.point(amenity.getLon(), amenity.getLat());
                            Geometry pointGeometry = JTS.transform(point, TRANSFORM);

                            Point center = geometryBuilder.point(request.getX(), request.getY());
                            Geometry centerGeometry = JTS.transform(center, TRANSFORM);

                            return centerGeometry.distance(pointGeometry);
                        } catch (TransformException e) {
                            throw new RuntimeException(e);
                        }
                    }).toList());*/

            getAmenityResponse response = getAmenityResponse.newBuilder()
                    .addAllAmenities(amenities.parallelStream()
                            .skip(request.getSkip())
                            .limit(request.getTake())
                            .map(OsmServiceImpl::toAmenityResponse)
                            .toList())
                    .setTotal(amenities.parallelStream().count())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getRoadById(getRoadByIdRequest request, StreamObserver<getRoadByIdResponse> responseObserver) {
        OsmObject way;
        try {
            MapLogger.backendLogRoadRequest((int) request.getId());
            way = DataAccessor.getInstance().getRoad(data, request.getId());
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        Road road = toRoadResponse(way, data);

        getRoadByIdResponse response = getRoadByIdResponse.newBuilder()
                .setRoad(road)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getRoadsInBoundingBox(getRoadsInBoundingBoxRequest request, StreamObserver<getRoadResponse> responseObserver) {
        //Circle.setTransform(false);  // switch source CRS to the right one

        try {
            MapLogger.backendLogRoadsRequest();

            List<OsmObject> roads = DataAccessor.getInstance().getRoadsInBoundingBox(data,
                    new BoundingBox(request.getX0(), request.getY0(), request.getX1(), request.getY1()),
                    request.getType());

            getRoadResponse response = getRoadResponse.newBuilder()
                    .addAllRoads(roads.parallelStream()
                            .skip(request.getSkip())
                            .limit(request.getTake())
                            .map(w -> toRoadResponse(w, data))
                            .toList())
                    .setTotal(roads.parallelStream().count())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getRoadsInCircle(getRoadsInCircleRequest request, StreamObserver<getRoadResponse> responseObserver) {
        //Circle.setTransform(false);  // switch source CRS to the right one

        try {
            MapLogger.backendLogRoadsRequest();

            List<OsmObject> roads = DataAccessor.getInstance().getRoadsInCircle(data,
                    new Circle(request.getX(), request.getY(), request.getRadius()),
                    request.getType());

            getRoadResponse response = getRoadResponse.newBuilder()
                    .addAllRoads(roads.parallelStream()
                            .skip(request.getSkip())
                            .limit(request.getTake())
                            .map(w -> toRoadResponse(w, data))
                            .toList())
                    .setTotal(roads.parallelStream().count())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void postReview(postReviewRequest request, StreamObserver<ReviewResponse> responseObserver) {
        ReviewData review = null;
        try {
            ReviewRequest payload = request.getReview();
            review = new ReviewData(1, payload.getUserName(), payload.getComment(), payload.getStars());
            DataAccessor.getInstance().addReview(request.getId(), review);
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        ReviewResponse response = ReviewResponse.newBuilder()
                .setId(review.getId())
                .setUserName(review.getUsername())
                .setComment(review.getComment())
                .setStars(review.getStars())
                .setDate(review.getDate().format(ReviewData.DTF))
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getReview(getReviewRequest request, StreamObserver<getReviewResponse> responseObserver) {
        try {
            List<ReviewResponse> reviews = DataAccessor.getInstance().getReview(request.getId()).parallelStream()
                    .map(d -> ReviewResponse.newBuilder()
                            .setId(d.getId())
                            .setUserName(d.getUsername())
                            .setComment(d.getComment())
                            .setStars(d.getStars())
                            .setDate(d.getDate().format(ReviewData.DTF))
                            .build())
                    .toList();

            getReviewResponse response = getReviewResponse.newBuilder()
                    .addAllReviews(reviews)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getReviewById(getReviewByIdRequest request, StreamObserver<getReviewByIdResponse> responseObserver) {
        try {
            Optional<ReviewResponse> review = DataAccessor.getInstance().getReview(request.getAmenityId()).parallelStream()
                    .filter(d -> d.getId() == request.getReviewId())
                    .map(d -> ReviewResponse.newBuilder()
                            .setId(d.getId())
                            .setUserName(d.getUsername())
                            .setComment(d.getComment())
                            .setStars(d.getStars())
                            .setDate(d.getDate().format(ReviewData.DTF))
                            .build())
                    .findFirst();

            throwIf(review.isEmpty(), () -> new NotFoundException(String.format("No review with id %d found", request.getReviewId())));

            getReviewByIdResponse response = getReviewByIdResponse.newBuilder()
                    .setReview(review.get())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void patchReview(patchReviewRequest request, StreamObserver<getReviewByIdResponse> responseObserver) {
        try {
            Optional<ReviewData> review = DataAccessor.getInstance().getReview(request.getAmenityId()).parallelStream()
                    .filter(d -> d.getId() == request.getReviewId())
                    .findFirst();

            throwIf(review.isEmpty(), () -> new NotFoundException(String.format("No review with id %d found", request.getReviewId())));

            if (!request.getReview().getUserName().isEmpty()) {
                review.get().setUsername(request.getReview().getUserName());
            }
            if (!request.getReview().getComment().isEmpty()) {
                review.get().setComment(request.getReview().getComment());
            }
            if (request.getReview().getStars() != 0) {
                review.get().setStars(request.getReview().getStars());
            }

            // TODO: do we have to update the date as well?

            getReviewByIdResponse response = getReviewByIdResponse.newBuilder()
                    .setReview(ReviewResponse.newBuilder()
                            .setId(review.get().getId())
                            .setUserName(review.get().getUsername())
                            .setComment(review.get().getComment())
                            .setStars(review.get().getStars())
                            .setDate(review.get().getDate().format(ReviewData.DTF))
                            .build()
                    )
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void putReview(putReviewRequest request, StreamObserver<putReviewResponse> responseObserver) {
        try {
            ReviewRequest payload = request.getReview();
            Optional<ReviewData> review = DataAccessor.getInstance().getReview(request.getAmenityId()).parallelStream()
                    .filter(d -> d.getId() == request.getReviewId())
                    .findFirst();

            ReviewData addition = null;
            if (review.isEmpty()) {
                addition = new ReviewData(request.getReviewId(), payload.getUserName(), payload.getComment(), payload.getStars());
                DataAccessor.getInstance().putReview(request.getAmenityId(), addition);
            } else {
                addition = ReviewData.fromExisting(review.get(), payload.getUserName(), payload.getComment(), payload.getStars());
                DataAccessor.getInstance().putReview(request.getAmenityId(), addition);
            }

            // TODO: do we have to update the date as well?

            putReviewResponse response = putReviewResponse.newBuilder()
                    .setReview(ReviewResponse.newBuilder()
                            .setId(addition.getId())
                            .setUserName(addition.getUsername())
                            .setComment(addition.getComment())
                            .setStars(addition.getStars())
                            .setDate(addition.getDate().format(ReviewData.DTF))
                            .build()
                    )
                    .setWasAdded(review.isEmpty())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void deleteReviewById(deleteReviewByIdRequest request, StreamObserver<deleteReviewByIdResponse> responseObserver) {
        try {
            DataAccessor.getInstance().deleteReview(request.getAmenityId(), request.getReviewId());
            responseObserver.onNext(deleteReviewByIdResponse.newBuilder().build());
            responseObserver.onCompleted();

        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void deleteReview(deleteReviewRequest request,
                             StreamObserver<deleteReviewByIdResponse> responseObserver) {
        try {
            DataAccessor.getInstance().deleteReviews(request.getAmenityId());
            responseObserver.onNext(deleteReviewByIdResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getRanking(getRankingRequest request, StreamObserver<getRankingResponse> responseObserver) {
        Circle.setTransform(true);  // switch source CRS to the right one

        try {
            Stream<RankedEntry> rankings = DataAccessor.getInstance().getAmenities()
                    .filter(n -> request.getType().equals(n.getTags().get("amenity")))
                    .filter(n -> {
                        try {
                            return !DataAccessor.getInstance().getReview(n.getId()).isEmpty();
                        } catch (InvalidArgumentException | NotFoundException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .map(n -> {
                        List<ReviewData> reviews = null;
                        try {
                            reviews = DataAccessor.getInstance().getReview(n.getId());
                        } catch (InvalidArgumentException | NotFoundException e) {
                            throw new RuntimeException(e);  // dirty hack
                        }
                        int reviewCount = reviews.size();
                        double averageStars = reviews.parallelStream()
                                .mapToDouble(ReviewData::getStars)
                                .sum() / reviewCount;
                        double normalizedAvgStars = Math.max(0, Math.min(1, (averageStars - 1) / 4));

                        double maxDistance = 20_000.;
                        double distance = 0.;
                        try {
                            GeometryBuilder geometryBuilder = new GeometryBuilder(GEOMETRY_FACTORY);
                            Point point1 = geometryBuilder.point(request.getX(), request.getY());
                            Geometry point1Geometry = JTS.transform(point1, TRANSFORM);

                            OsmNode node = data.getNodes().get(n.getId());
                            Point point2 = geometryBuilder.point(node.getLon(), node.getLat());
                            Geometry point2Geometry = JTS.transform(point2, TRANSFORM);

                            distance = point2Geometry.distance(point1Geometry);
                        } catch (TransformException e) {
                            throw new RuntimeException(e);
                        }

                        double normalizedDistance = Math.max(0, 1 - distance / maxDistance);

                        double overallScore = (normalizedAvgStars * 0.7) + (normalizedDistance * 0.3);

                        return RankedEntry.newBuilder()
                                .setOverallScore(overallScore)
                                .setAverageStars(averageStars)
                                .setDistance(distance)
                                .setReviewCount(reviewCount)
                                .setId(n.getId())
                                .build();
                    });

            if (request.getOrderAscending()) {
                rankings = rankings.sorted(Comparator.comparing(re -> re.getOverallScore()));
            } else {
                rankings = rankings.sorted(Comparator.comparing(RankedEntry::getOverallScore).reversed());
            }

            getRankingResponse response = getRankingResponse.newBuilder()
                    .addAllRankings(rankings.toList())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (RuntimeException ex) {
            if (ex.getCause() instanceof NotFoundException) {
                responseObserver.onError(Status.NOT_FOUND
                        .withDescription(ex.getCause().getMessage())
                        .asRuntimeException());
            } else if (ex.getCause() instanceof InvalidArgumentException) {
                responseObserver.onError(Status.INVALID_ARGUMENT
                        .withDescription(ex.getCause().getMessage())
                        .asRuntimeException());
            } else {
                throw ex;
            }
        }
    }

    // http://localhost:8010/tile/14/8894/5757.png
    // http://localhost:8010/tile/14/8894/5757.png?layers=water
    // issue with #0 id=1270777 type=GeometryCollection srid=0 points=4412
    // type residential
    @Override
    public void getTile(getTileRequest request, StreamObserver<getTileResponse> responseObserver) {
        try {
            int z = request.getZ();
            int x = request.getX();
            int y = request.getY();
            String layer = request.getLayer();

            var lookupBbox = WebMercator.tileQueryToBbox(x, y, z, 0.10);
            System.out.println("BBox: " + lookupBbox);
            var renderBbox = WebMercator.tileQueryToBbox(x, y, z, 0.0);
            System.out.println("BBox: " + renderBbox);

            var features = DataAccessor.getInstance().getTileObjectsInBoundingBox(lookupBbox);
            if (features == null) {
                features = List.of();
            }

            var listofobj = TileRenderer.getDrawnLayers(features);
            var idsofobj = TileRenderer.getDrawnObjectIds(features);

            MapLogger.backendLogMapRequest(x, y, z, listofobj);
            MapLogger.backendLogMapEntities(idsofobj);

            BufferedImage img = TileRenderer.renderTile(renderBbox, layer, features);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, "png", out);
            ByteString bytes = ByteString.copyFrom(out.toByteArray());

            getTileResponse response = getTileResponse.newBuilder()
                    .setImage(bytes)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (InterruptedException | ExecutionException | IOException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getHeatmap(getHeatmapRequest request, StreamObserver<getHeatmapResponse> responseObserver) {
        // !!! PLEASE DONT DO THIS HERE; THIS MESSES UP THE COORDS !!!
        // Circle.setTransform(false);  // switch source CRS to the right one

        try {
            BoundingBox area = Utilities.tileToBoundingBox(request.getX(), request.getY(), request.getZoom());
            System.out.println("HEATMAPBBOX: " + area);
//            System.out.println("Area: " + area.toString());
            BoundingBox[] boundingBoxes = Utilities.splitBoundingBox(area, request.getGrid());
            System.out.println("HEATMAPBBOX: " + Arrays.toString(boundingBoxes));
//            System.out.println("Bounding boxes: " + Arrays.toString(boundingBoxes));

            List<OsmObject> prefilteredAmenities = DataAccessor.getInstance()
                    .getAmenitiesInBoundingBox(area, request.getType());

            ExecutorService threadPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
            List<HeatmapCellWorker> workers = new ArrayList<>();
            for (BoundingBox box : boundingBoxes) {
                workers.add(new HeatmapCellWorker(box, prefilteredAmenities, request.getMaxScaling()));
            }

            List<Future<Color>> futures = threadPool.invokeAll(workers);

            final int WIDTH = 512;
            final int HEIGHT = 512;
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_3BYTE_BGR);
            Graphics2D context = image.createGraphics();
            for (int i = 0; i < futures.size(); i++) {
                int x = i % request.getGrid();
                int y = i / request.getGrid();
                Color color = futures.get(i).get();
                context.setColor(new java.awt.Color(color.getRed(), color.getGreen(), color.getBlue()));
                context.fillRect(
                        (int) (x * (float) WIDTH / request.getGrid()),
                        (int) (y * (float) HEIGHT / request.getGrid()),
                        WIDTH,  // overdraw to prevent gaps
                        HEIGHT);
            }
            context.dispose();

            BufferedImage mirrored = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_3BYTE_BGR);
            context = mirrored.createGraphics();

            AffineTransform ty = AffineTransform.getScaleInstance(1, -1);
            ty.translate(0, -HEIGHT);

            context.drawImage(image, ty, null);
            context.dispose();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(mirrored, "png", out);
            ByteString bytes = ByteString.copyFrom(out.toByteArray());

            getHeatmapResponse response = getHeatmapResponse.newBuilder()
                    .setImage(bytes)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (InterruptedException | ExecutionException | IOException e) {
            throw new RuntimeException(e);

        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getUsage(getUsageRequest request, StreamObserver<getUsageResponse> responseObserver) {
        BoundingBox box = new BoundingBox(request.getX0(), request.getY0(), request.getX1(), request.getY1());

        List<OsmObject> objects = DataAccessor.getInstance().getObjectsInBoundingBox(box);

        //System.out.println(objects.size());

        Geometry boxGeom = box.transform();
        double boxArea = boxGeom.getArea();
        //System.out.println(boxGeom);

        Map<String, Double> areas = new HashMap<>();

        for (OsmObject object : objects) {
            String curr_type = object.getTags().get("landuse");

            try {
                Geometry geom = object.getGeometry();
                Geometry intersection = boxGeom.intersection(geom);
                double area = intersection.getArea();

                if (area > 0) {
                    areas.merge(curr_type, area, Double::sum);
                } else {
                    //System.out.println(object.getId() + " " + curr_type + " " + area);
                    //System.out.println(object.getGeometry());
                }
            } catch (TopologyException e) {
                continue;
            }
        }

        List<Map.Entry<String, Double>> areas_sorted =
                areas.entrySet().stream()
                        .sorted(Map.Entry.comparingByValue())
                        .toList();

        getUsageResponse.Builder response = getUsageResponse.newBuilder();
        response.setArea(boxArea);

        for (Map.Entry<String, Double> entry : areas_sorted) {
            double area = entry.getValue();
            double share = area / boxArea;
            String type = entry.getKey();

            response.addUsages(UsageEntry.newBuilder()
                    .setArea(area)
                    .setShare(share)
                    .setType(type)
                    .build()
            );
        }

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();

    }

    @Override
    public void getRoute(getRouteRequest request, StreamObserver<getRouteResponse> responseObserver) {

        OsmNode startNode, endNode;
        try {
            startNode = routeGraph.getVertex(request.getStartId());
            endNode = routeGraph.getVertex(request.getEndId());
        } catch (InvalidArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        } catch (NotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
            return;
        }

        // init dijkstra
        Long startNodeId = startNode.getId();
        Long endNodeId = endNode.getId();

        Map<Long, Double> distances = new HashMap<>();
        Map<Long, Long> visited = new HashMap<>();
        PriorityQueue<Long> queue = new PriorityQueue<>(Comparator.comparingDouble(distances::get));

        for (Long currId : routeGraph.getAdjacencyMap().keySet()) {
            distances.put(currId, Double.POSITIVE_INFINITY);
        }
        distances.put(startNodeId, 0.0);
        queue.add(startNodeId);

        // dijkstra loop
        while (!queue.isEmpty()) {
            long current = queue.poll();

            if (current == endNodeId) {
                break;
            }

            List<Edge> neighbors = routeGraph.getAdjacencyMap().getOrDefault(current, Collections.emptyList());
            for (Edge edge : neighbors) {
                long neighbor = edge.getEndId();

                double weight = routeGraph.getEdgeWeight(edge, request.getWeighting());
                double newDist = distances.get(current) + weight;

                if (newDist < distances.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    distances.put(neighbor, newDist);
                    visited.put(neighbor, current);

                    queue.remove(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        // reconstruct path
        List<Edge> path = new ArrayList<>();
        Long current = endNodeId;
        while (visited.containsKey(current)) {
            Long prev = visited.get(current);

            Long finalCurrent = current;
            Edge e = routeGraph.getAdjacencyMap().get(prev).stream()
                    .filter(edge -> edge.getEndId() == finalCurrent)
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Edge not found"));

            path.add(e);
            current = prev;
        }

        // reverse path so it's in the correct order
        // p.s.: don't reverse so it matches sample response
        //Collections.reverse(path);

        double length = 0.0;
        double time = 0.0;
        getRouteResponse.Builder response = getRouteResponse.newBuilder();

        List<Long> nodeRefs = new ArrayList<>();
        for (Edge edge : path) {
            double curr_length = edge.getGeometry().getLength();
            length += curr_length;
            // km/h to m/s, divide by 60 to get minutes
            time += curr_length / (routeGraph.getEdgeSpeed(edge) * 1000.0 / 60.0);

            if (nodeRefs.contains(edge.getWayId())) {
                continue;
            }
            nodeRefs.add(edge.getWayId());

            OsmObject way;
            try {
                way = DataAccessor.getInstance().getRoad(data, edge.getWayId());
            } catch (InvalidArgumentException e) {
                responseObserver.onError(Status.INVALID_ARGUMENT
                        .withDescription(e.getMessage())
                        .asRuntimeException());
                return;
            } catch (NotFoundException e) {
                responseObserver.onError(Status.NOT_FOUND
                        .withDescription(e.getMessage())
                        .asRuntimeException());
                return;
            }

            Road road = toRoadResponse(way, data);

            response.addRoads(road);
        }

        response.setLength(length);

        double time_rounded = BigDecimal.valueOf(time).setScale(16, RoundingMode.HALF_UP).doubleValue();
        response.setTime(time_rounded);

        responseObserver.onNext(response.build());
        responseObserver.onCompleted();
    }
}
