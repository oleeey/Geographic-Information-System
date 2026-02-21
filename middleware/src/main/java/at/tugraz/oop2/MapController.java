package at.tugraz.oop2;

import at.tugraz.oop2.exceptions.*;
import at.tugraz.oop2.geo.BoundingBox;
import at.tugraz.oop2.geo.Circle;
import at.tugraz.oop2.geo.Coordinates;
import at.tugraz.oop2.pojos.Amenity;
import at.tugraz.oop2.pojos.Review;
import at.tugraz.oop2.pojos.Road;
import at.tugraz.oop2.responses.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;

import static at.tugraz.oop2.utils.Utilities.*;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 17.10.2025 14:16
 */
@Slf4j
@RestController
public class MapController {

    public MapController() {
        log.debug("MapController()");
    }

    @GetMapping(value = "/amenities", params = {"bbox.tl.x", "bbox.tl.y", "bbox.br.x", "bbox.br.y", "!point.x", "!point.y", "!point.d"})
    public AmenitiesResponse getAmenities(
            @RequestParam(name = "amenity", defaultValue = "") String amenity,
            @RequestParam(name = "bbox.tl.x") double topLeftX,
            @RequestParam(name = "bbox.tl.y") double topLeftY,
            @RequestParam(name = "bbox.br.x") double bottomRightX,
            @RequestParam(name = "bbox.br.y") double bottomRightY,
            @RequestParam(name = "take", defaultValue = "50") Integer maxResults,
            @RequestParam(name = "skip", defaultValue = "0") Integer pageOffset
    ) {
        var bbox = new BoundingBox(topLeftX, topLeftY, bottomRightX, bottomRightY);
        if (!bbox.isValid()) {
            throw new MalformedBoundingBoxException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .maxInboundMessageSize(50 * 1024 * 1024)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel).withDeadlineAfter(1, TimeUnit.MINUTES);

        at.tugraz.oop2.OsmServiceProto.getAmenitiesInBoundingBoxRequest request = at.tugraz.oop2.OsmServiceProto.getAmenitiesInBoundingBoxRequest
                .newBuilder()
                .setX0(topLeftX)
                .setY0(topLeftY)
                .setX1(bottomRightX)
                .setY1(bottomRightY)
                .setType(amenity)
                .setTake(maxResults)
                .setSkip(pageOffset)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getAmenityResponse amenities = stub.getAmenitiesInBoundingBox(request);
            List<Amenity> amenityList = AmenityListFromProto(amenities.getAmenitiesList());
            var response = new AmenitiesResponse();
            response.setEntries(amenityList);
            response.setPaging(new Pagination(pageOffset, maxResults, amenities.getTotal()));
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping(value = "/amenities", params = {"point.x", "point.y", "point.d", "!bbox.tl.x", "!bbox.tl.y", "!bbox.br.x", "!bbox.br.y"})
    public AmenitiesResponse getAmenities(
            @RequestParam(name = "amenity", defaultValue = "") String amenity,
            @RequestParam(name = "point.x") double centerX,
            @RequestParam(name = "point.y") double centerY,
            @RequestParam(name = "point.d") double radius,
            @RequestParam(name = "take", defaultValue = "50") Integer maxResults,
            @RequestParam(name = "skip", defaultValue = "0") Integer pageOffset
    ) {
        var circle = new Circle(centerX, centerY, radius);
        if (!circle.getCenter().isValid()) {
            throw new MalformedCoordinatesException();
        } else if (circle.getRadius() < 0) {
            throw new NegativeRadiusException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getAmenitiesInCircleRequest request = at.tugraz.oop2.OsmServiceProto.getAmenitiesInCircleRequest
                .newBuilder()
                .setX(centerX)
                .setY(centerY)
                .setRadius(radius)
                .setType(amenity)
                .setTake(maxResults)
                .setSkip(pageOffset)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getAmenityResponse amenities = stub.getAmenitiesInCircle(request);
            List<Amenity> amenityList = AmenityListFromProto(amenities.getAmenitiesList());
            var response = new AmenitiesResponse();
            response.setEntries(amenityList);
            response.setPaging(new Pagination(pageOffset, maxResults, amenities.getTotal()));
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("/amenities")
    public void handleMalformedRequestsAmenities() {
        throw new MalformedFilterException();
    }

    @GetMapping("/amenities/{id}")
    public Amenity getAmenityById(
            @PathVariable("id") BigInteger id
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getAmenityByIdRequest request = at.tugraz.oop2.OsmServiceProto.getAmenityByIdRequest.newBuilder().setId(id.longValue()).build();

        try {
            at.tugraz.oop2.OsmServiceProto.getAmenityByIdResponse response = stub.getAmenityById(request);
            return AmenityFromProto(response.getAmenity());

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping(value = "/roads", params = {"bbox.tl.x", "bbox.tl.y", "bbox.br.x", "bbox.br.y", "!point.x", "!point.y", "!point.d"})
    public RoadsResponse getRoads(
            @RequestParam(name = "road", defaultValue = "") String road,
            @RequestParam(name = "bbox.tl.x") double topLeftX,
            @RequestParam(name = "bbox.tl.y") double topLeftY,
            @RequestParam(name = "bbox.br.x") double bottomRightX,
            @RequestParam(name = "bbox.br.y") double bottomRightY,
            @RequestParam(name = "take", defaultValue = "50") Integer maxResults,
            @RequestParam(name = "skip", defaultValue = "0") Integer pageOffset
    ) {
        var bbox = new BoundingBox(topLeftX, topLeftY, bottomRightX, bottomRightY);
        if (!bbox.isValid()) {
            throw new MalformedBoundingBoxException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getRoadsInBoundingBoxRequest request = at.tugraz.oop2.OsmServiceProto.getRoadsInBoundingBoxRequest
                .newBuilder()
                .setX0(topLeftX)
                .setY0(topLeftY)
                .setX1(bottomRightX)
                .setY1(bottomRightY)
                .setType(road)
                .setTake(maxResults)
                .setSkip(pageOffset)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getRoadResponse roads = stub.getRoadsInBoundingBox(request);
            List<Road> roadList = RoadListFromProto(roads.getRoadsList());
            var response = new RoadsResponse();
            response.setEntries(roadList);
            response.setPaging(new Pagination(pageOffset, maxResults, roads.getTotal()));
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping(value = "/roads", params = {"point.x", "point.y", "point.d", "!bbox.tl.x", "!bbox.tl.y", "!bbox.br.x", "!bbox.br.y"})
    public RoadsResponse getRoads(
            @RequestParam(name = "road", defaultValue = "") String road,
            @RequestParam(name = "point.x") double centerX,
            @RequestParam(name = "point.y") double centerY,
            @RequestParam(name = "point.d") double radius,
            @RequestParam(name = "take", defaultValue = "50") Integer maxResults,
            @RequestParam(name = "skip", defaultValue = "0") Integer pageOffset
    ) {
        var circle = new Circle(centerY, centerX, radius);
        if (!circle.getCenter().isValid()) {
            throw new MalformedCoordinatesException();
        } else if (circle.getRadius() < 0) {
            throw new NegativeRadiusException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getRoadsInCircleRequest request = at.tugraz.oop2.OsmServiceProto.getRoadsInCircleRequest
                .newBuilder()
                .setX(centerX)
                .setY(centerY)
                .setRadius(radius)
                .setType(road)
                .setTake(maxResults)
                .setSkip(pageOffset)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getRoadResponse roads = stub.getRoadsInCircle(request);
            List<Road> roadList = RoadListFromProto(roads.getRoadsList());
            var response = new RoadsResponse();
            response.setEntries(roadList);
            response.setPaging(new Pagination(pageOffset, maxResults, roads.getTotal()));
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("/roads")
    public void handleMalformedRequestsRoads() {
        throw new MalformedFilterException();
    }

    @GetMapping("/roads/{id}")
    public Road getRoadById(
            @PathVariable("id") BigInteger id
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getRoadByIdRequest request = at.tugraz.oop2.OsmServiceProto.getRoadByIdRequest.newBuilder().setId(id.longValue()).build();

        try {
            at.tugraz.oop2.OsmServiceProto.getRoadByIdResponse response = stub.getRoadById(request);
            return RoadFromProto(response.getRoad());
        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/amenities/{id}/reviews")
    public Review review(
            @PathVariable("id") BigInteger id,
            @RequestBody Review body
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.postReviewRequest request = at.tugraz.oop2.OsmServiceProto.postReviewRequest
                .newBuilder()
                .setId(id.longValue())
                .setReview(at.tugraz.oop2.OsmServiceProto.ReviewRequest
                        .newBuilder()
                        .setUserName(body.getUserName())
                        .setComment(body.getComment())
                        .setStars(body.getStars())
                        .build())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.ReviewResponse review = stub.postReview(request);
            return ReviewFromProto(review);
        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("amenities/{id}/reviews")
    public ReviewsResponse getReviews(
            @PathVariable("id") BigInteger id
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getReviewRequest request = at.tugraz.oop2.OsmServiceProto.getReviewRequest
                .newBuilder()
                .setId(id.longValue())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getReviewResponse reviews = stub.getReview(request);
            List<Review> reviewList = ReviewListFromProto(reviews.getReviewsList());
            var response = new ReviewsResponse();
            response.setReviews(reviewList);
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("amenities/{id}/reviews/{reviewId}")
    public Review getReviewById(
            @PathVariable("id") BigInteger id,
            @PathVariable("reviewId") BigInteger reviewId
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0 || reviewId.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getReviewByIdRequest request = at.tugraz.oop2.OsmServiceProto.getReviewByIdRequest
                .newBuilder()
                .setReviewId(reviewId.longValue())
                .setAmenityId(id.longValue())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getReviewByIdResponse response = stub.getReviewById(request);
            Review review = ReviewFromProto(response.getReview());
            return review;

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @PatchMapping("amenities/{id}/reviews/{reviewId}")
    public Review patchReview(
            @PathVariable("id") BigInteger id,
            @PathVariable("reviewId") BigInteger reviewId,
            @RequestBody Review body
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0 || reviewId.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        if ((body.getComment() != null && body.getComment().isEmpty()) ||
                (body.getUserName() != null && body.getUserName().isEmpty()) ||
                (body.getStars() != null && (body.getStars() < 1 || body.getStars() > 5))) {
            throw new IllegalArgumentException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);

        // ChatGPT
        at.tugraz.oop2.OsmServiceProto.ReviewRequest.Builder reviewBuilder = at.tugraz.oop2.OsmServiceProto.ReviewRequest.newBuilder();
        if (body.getUserName() != null) {
            reviewBuilder.setUserName(body.getUserName());
        }
        if (body.getComment() != null) {
            reviewBuilder.setComment(body.getComment());
        }
        if (body.getStars() != null) {
            reviewBuilder.setStars(body.getStars());
        }

        at.tugraz.oop2.OsmServiceProto.patchReviewRequest request = at.tugraz.oop2.OsmServiceProto.patchReviewRequest
                .newBuilder()
                .setAmenityId(id.longValue())
                .setReviewId(reviewId.longValue())
                .setReview(reviewBuilder.build())
                .build();
        // End
        try {
            at.tugraz.oop2.OsmServiceProto.getReviewByIdResponse response = stub.patchReview(request);
            Review review = ReviewFromProto(response.getReview());
            return review;

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @PutMapping("amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<Review> putReview(
            @PathVariable("id") BigInteger id,
            @PathVariable("reviewId") BigInteger reviewId,
            @RequestBody Review body
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0 || reviewId.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        if (body.getStars() == null) {
            throw new NullPointerException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.putReviewRequest request = at.tugraz.oop2.OsmServiceProto.putReviewRequest
                .newBuilder()
                .setAmenityId(id.longValue())
                .setReviewId(reviewId.longValue())
                .setReview(at.tugraz.oop2.OsmServiceProto.ReviewRequest
                        .newBuilder()
                        .setUserName(body.getUserName())
                        .setComment(body.getComment())
                        .setStars(body.getStars())
                        .build())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.putReviewResponse response = stub.putReview(request);
            boolean wascreated = response.getWasAdded();
            Review review = ReviewFromProto(response.getReview());
            HttpStatus status = wascreated ? HttpStatus.CREATED : HttpStatus.OK;

            return ResponseEntity.status(status).body(review);

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @DeleteMapping("amenities/{id}/reviews/{reviewId}")
    public ResponseEntity deleteReviewById(
            @PathVariable("id") BigInteger id,
            @PathVariable("reviewId") BigInteger reviewId
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0 || reviewId.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.deleteReviewByIdRequest request = at.tugraz.oop2.OsmServiceProto.deleteReviewByIdRequest
                .newBuilder()
                .setAmenityId(id.longValue())
                .setReviewId(reviewId.longValue())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.deleteReviewByIdResponse response = stub.deleteReviewById(request);
            return ResponseEntity.ok(Map.of());

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @DeleteMapping("amenities/{id}/reviews")
    public ResponseEntity deleteReviews(
            @PathVariable("id") BigInteger id
    ) {
        if (id.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.deleteReviewRequest request = at.tugraz.oop2.OsmServiceProto.deleteReviewRequest
                .newBuilder()
                .setAmenityId(id.longValue())
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.deleteReviewByIdResponse response = stub.deleteReview(request);
            return ResponseEntity.ok(Map.of());

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("amenities/ranking")
    public RankingResponse getRanking(
            @RequestParam(name = "type") String type,
            @RequestParam(name = "rankingOrder", defaultValue = "desc") String rankingOrder,
            @RequestParam(name = "x") double pointX,
            @RequestParam(name = "y") double pointY
    ) {
        Coordinates point = new Coordinates(pointY, pointX);
        if (!point.isValid()) {
            throw new MalformedCoordinatesException();
        }

        List<String> valid_types = List.of(
                "bar",
                "biergarten",
                "cafe",
                "fast_food",
                "food_court",
                "ice_cream",
                "pub",
                "restaurant"
        );

        List<String> valid_orders = List.of("asc", "desc");

        if (!valid_types.contains(type) || !valid_orders.contains(rankingOrder)) {
            throw new IllegalArgumentException();
        }

        boolean orderAscending = rankingOrder.equalsIgnoreCase("asc");

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getRankingRequest request = at.tugraz.oop2.OsmServiceProto.getRankingRequest
                .newBuilder()
                .setType(type)
                .setOrderAscending(orderAscending)
                .setX(pointX)
                .setY(pointY)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getRankingResponse ranking = stub.getRanking(request);
            var response = new RankingResponse();
            response.setRankings(RankingListFromProto(ranking.getRankingsList()));
            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            //TODO: 400: road or amenity type wrong, 404: no amenity with id
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("/tile/{z}/{x}/{y}.png")
    public ResponseEntity<byte[]> getTile(
            @PathVariable int z,
            @PathVariable int x,
            @PathVariable int y,
            @RequestParam(name = "layers", defaultValue = "motorway", required = false) String layer
    ) {
        if (z < 0 || z > 19) {
            throw new ZoomOutOfBoundsException();
        }

        if (x < 0 || x > (1 << z)) {
            throw new TileOutOfBoundsException();
        }

        if (y < 0 || y > (1 << z)) {
            throw new TileOutOfBoundsException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();

        var stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        var request = at.tugraz.oop2.OsmServiceProto.getTileRequest
                .newBuilder()
                .setZ(z)
                .setX(x)
                .setY(y)
                .setLayer(layer)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getTileResponse response = stub.getTile(request);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(response.getImage().toByteArray());

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND -> throw new NoSuchElementException();
                case INVALID_ARGUMENT -> throw new IllegalArgumentException();
                case INTERNAL -> throw new ServerException();
                default -> throw new RuntimeException(e);
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping("/heatmap/{z}/{x}/{y}.png")
    public ResponseEntity<byte[]> getHeatmap(
            @PathVariable("z") Integer zoom,
            @PathVariable("x") Integer x,
            @PathVariable("y") Integer y,
            @RequestParam(name = "grid", defaultValue = "5") Integer grid,
            @RequestParam(name = "filter", defaultValue = "") String filter,
            @RequestParam(name = "maxScaling", defaultValue = "5") Integer maxScaling
    ) {
        if (zoom < 0 || zoom > 19) {
            throw new ZoomOutOfBoundsException();
        }

        if (x < 0 || x > (1 << zoom)) {
            throw new TileOutOfBoundsException();
        }

        if (y < 0 || y > (1 << zoom)) {
            throw new TileOutOfBoundsException();
        }

        if (grid <= 0) {
            throw new InvalidGridParameterException();
        }

        if (maxScaling <= 0) {
            throw new InvalidMaxScalingParameterException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        at.tugraz.oop2.OsmServiceProto.getHeatmapRequest request = at.tugraz.oop2.OsmServiceProto.getHeatmapRequest
                .newBuilder()
                .setZoom(zoom)
                .setX(x)
                .setY(y)
                .setGrid(grid)
                .setType(filter)
                .setMaxScaling(maxScaling)
                .build();

        try {
            at.tugraz.oop2.OsmServiceProto.getHeatmapResponse response = stub.getHeatmap(request);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(response.getImage().toByteArray());

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND -> throw new NoSuchElementException();
                case INVALID_ARGUMENT -> throw new IllegalArgumentException();
                case INTERNAL -> throw new ServerException();
                default -> throw new RuntimeException(e);
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping(value = "/usage", params = {"bbox.tl.x", "bbox.tl.y", "bbox.br.x", "bbox.br.y"})
    public UsageResponse getUsage(
            @RequestParam(name = "bbox.tl.x") double topLeftX,
            @RequestParam(name = "bbox.tl.y") double topLeftY,
            @RequestParam(name = "bbox.br.x") double bottomRightX,
            @RequestParam(name = "bbox.br.y") double bottomRightY
    ) {
        var bbox = new BoundingBox(topLeftX, topLeftY, bottomRightX, bottomRightY);
        if (!bbox.isValid()) {
            throw new MalformedBoundingBoxException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        OsmServiceProto.getUsageRequest request = OsmServiceProto.getUsageRequest
                .newBuilder()
                .setX0(topLeftX)
                .setY0(topLeftY)
                .setX1(bottomRightX)
                .setY1(bottomRightY)
                .build();

        try {
            OsmServiceProto.getUsageResponse usages = stub.getUsage(request);
            var response = new UsageResponse();
            response.setUsages(UsageListFromProto(usages.getUsagesList()));
            response.setArea(usages.getArea());

            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }

    @GetMapping(value = "/route", params = {"from", "to"})
    public RouteResponse getRoute(
            @RequestParam(name = "from") BigInteger startId,
            @RequestParam(name = "to") BigInteger endId,
            @RequestParam(name = "weighting", defaultValue = "length") String weighting
    ) {
        if (startId.compareTo(BigInteger.ZERO) < 0 ||  endId.compareTo(BigInteger.ZERO) < 0) {
            throw new NegativeIdException();
        }

        ManagedChannel channel = ManagedChannelBuilder.forTarget(MapApplication.TARGET)
                .usePlaintext()
                .build();
        at.tugraz.oop2.OsmServiceGrpc.OsmServiceBlockingStub stub = at.tugraz.oop2.OsmServiceGrpc.newBlockingStub(channel);
        OsmServiceProto.getRouteRequest request = OsmServiceProto.getRouteRequest
                .newBuilder()
                .setStartId(startId.longValue())
                .setEndId(endId.longValue())
                .setWeighting(weighting)
                .build();

        try {
            OsmServiceProto.getRouteResponse route = stub.getRoute(request);
            var response = new RouteResponse();
            response.setRoads(RoadListFromProto(route.getRoadsList()));
            response.setLength(route.getLength());
            response.setTime(route.getTime());

            return response;

        } catch (io.grpc.StatusRuntimeException e) {
            switch (e.getStatus().getCode()) {
                case NOT_FOUND:
                    throw new NoSuchElementException();
                case INVALID_ARGUMENT:
                    throw new IllegalArgumentException();
                case INTERNAL:
                    throw new ServerException();
                default:
                    throw new RuntimeException();
            }
        } finally {
            channel.shutdown();
        }
    }
}
