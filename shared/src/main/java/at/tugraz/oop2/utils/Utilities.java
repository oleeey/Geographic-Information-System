package at.tugraz.oop2.utils;

import at.tugraz.oop2.OsmServiceProto;
import at.tugraz.oop2.geo.Coordinates;
import at.tugraz.oop2.pojos.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 18.10.2025 09:13
 */
public final class Utilities {
    /**
     * Custom method to automatically throw a user-defined exception
     * if the given expression (parameter) is false. It's similar to
     * assert without the ability to turn it off accidentally.
     * @param shouldThrow whether to throw or not
     * @param constructor a Supplier which instantiates the Throwable
     * @param <T> a Throwable
     * @throws T if shouldThrow is true
     */
    public static<T extends Throwable> void throwIf(
            boolean shouldThrow,
            Supplier<? extends T> constructor
    ) throws T {
        if (shouldThrow) {
            throw constructor.get();
        }
    }

    /**
     * This specialized method is an overload of the generic
     * {@link Utilities#throwIf(boolean, Supplier)} helper
     * method, but for RuntimeException.
     * @param shouldThrow whether to throw or not
     * @throws RuntimeException if shouldThrow is true
     */
    public static void throwIf(boolean shouldThrow) throws RuntimeException {
        throwIf(shouldThrow, RuntimeException::new);
    }

    /**
     * Checks whether the provided port is
     * in the range of registered TCP ports.
     * @param port the port to check
     * @return whether 1024 ≤ port ≤ 49151
     */
    public static boolean isValidPort(int port) {
        return port >= 1024 && port <= 49151;
    }


    public static List<Amenity> AmenityListFromProto(List<OsmServiceProto.Amenity> amenities) {
        List<Amenity> amenityList = new ArrayList<>();
        for (OsmServiceProto.Amenity amenity : amenities) {
            amenityList.add(AmenityFromProto(amenity));
        }

        return amenityList;
    }

    public static Amenity AmenityFromProto(at.tugraz.oop2.OsmServiceProto.Amenity proto) {
        Amenity amenity = new Amenity();
        amenity.setId(BigInteger.valueOf(proto.getId()));
        amenity.setName(proto.getName());
        amenity.setGeom(proto.getGeoJson());
        amenity.setTags(proto.getTagsMap());
        amenity.setType(proto.getType());

        return amenity;
    }

    public static Road RoadFromProto(at.tugraz.oop2.OsmServiceProto.Road proto) {
        Road road = new Road();
        road.setId(BigInteger.valueOf(proto.getId()));
        road.setName(proto.getName());
        road.setGeom(proto.getGeoJson());
        road.setTags(proto.getTagsMap());
        road.setType(proto.getType());
        List<BigInteger> child_ids = new ArrayList<>();
        for (long id: proto.getChildIdsList()) {
            child_ids.add(BigInteger.valueOf(id));
        }
        road.setChild_ids(child_ids);

        return road;
    }

    public static List<Road> RoadListFromProto(List<at.tugraz.oop2.OsmServiceProto.Road> roads) {
        List<Road> roadList = new ArrayList<>();
        for (OsmServiceProto.Road road : roads) {
            roadList.add(RoadFromProto(road));
        }

        return roadList;
    }

    public static Review ReviewFromProto(OsmServiceProto.ReviewResponse proto) {
        Review review = new Review();
        review.setId(BigInteger.valueOf(proto.getId()));
        review.setUserName(proto.getUserName());
        review.setComment(proto.getComment());
        review.setStars(proto.getStars());
        review.setDate(LocalDate.parse(proto.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));

        return review;
    }

    public static List<Review> ReviewListFromProto(List<OsmServiceProto.ReviewResponse> reviews) {
        List<Review> reviewList = new ArrayList<>();
        for (OsmServiceProto.ReviewResponse review : reviews) {
            reviewList.add(ReviewFromProto(review));
        }

        return reviewList;
    }

    public static Ranking RankingFromProto(OsmServiceProto.RankedEntry proto) {
        Ranking ranking = new Ranking();
        ranking.setAmenityId(BigInteger.valueOf(proto.getId()));
        ranking.setAverageStars(proto.getAverageStars());
        ranking.setReviewCount(proto.getReviewCount());
        ranking.setDistance(proto.getDistance());
        ranking.setOverallScore(proto.getOverallScore());

        return ranking;
    }

    public static List<Ranking> RankingListFromProto(List<OsmServiceProto.RankedEntry> ranking) {
        List<Ranking> rankingList = new ArrayList<>();
        for (OsmServiceProto.RankedEntry entry : ranking) {
            rankingList.add(RankingFromProto(entry));
        }

        return rankingList;
    }

    public static Usage UsageFromProto(OsmServiceProto.UsageEntry proto) {
        Usage usage = new Usage();
        usage.setType(proto.getType());
        usage.setShare(proto.getShare());
        usage.setArea(proto.getArea());

        return usage;
    }

    public static List<Usage> UsageListFromProto(List<OsmServiceProto.UsageEntry> usage) {
        List<Usage> usageList = new ArrayList<>();
        for (OsmServiceProto.UsageEntry entry : usage) {
            usageList.add(UsageFromProto(entry));
        }

        return usageList;
    }
}
