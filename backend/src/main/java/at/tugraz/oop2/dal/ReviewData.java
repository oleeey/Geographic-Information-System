package at.tugraz.oop2.dal;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import static at.tugraz.oop2.utils.Utilities.throwIf;

/**
 * Maxim (c) 2025 - All Rights Reserved!
 * It is not permitted to distribute, copy,
 * create derivative works, or similar without
 * prior consent of the Author!
 * <p>
 * Author: Maxim
 * Created: 30.11.2025 11:06
 */
@Getter
public class ReviewData {

    private long id;

    private String username;
    private String comment;
    private int stars;

    @Setter
    private LocalDate date;

    public static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static ReviewData fromExisting(ReviewData reviewData, String username, String comment, int stars) throws InvalidArgumentException {
        ReviewData newReviewData = new ReviewData(
                reviewData.getId(),
                reviewData.getUsername(),
                reviewData.getComment(),
                reviewData.getStars(),
                reviewData.getDate());

        try {
            newReviewData.setUsername(username);
        } catch (IllegalArgumentException ignored) {}

        try {
            newReviewData.setComment(comment);
        } catch (IllegalArgumentException ignored) {}

        try {
            newReviewData.setStars(stars);
        } catch (IllegalArgumentException ignored) {}

        return newReviewData;
    }

    public ReviewData(long id, String username, String comment, int stars) throws InvalidArgumentException {
        setId(id);
        setUsername(username);
        setComment(comment);
        setStars(stars);
        date = LocalDate.now();
    }

    public ReviewData(long id, String username, String comment, int stars, LocalDate date) throws InvalidArgumentException {
        setId(id);
        setUsername(username);
        setComment(comment);
        setStars(stars);
        setDate(date);
    }

    public void setId(long id) throws InvalidArgumentException {
        throwIf(id <= 0, () -> new InvalidArgumentException("Review id must be a positive integer"));
        this.id = id;
    }

    public void setUsername(String username) throws InvalidArgumentException {
        throwIf(username == null, () -> new InvalidArgumentException("Review username must not be null"));
        throwIf(username.isEmpty(), () -> new InvalidArgumentException("Review username must not be empty"));
        this.username = username;
    }

    public void setComment(String comment) throws InvalidArgumentException {
        throwIf(comment == null, () -> new InvalidArgumentException("Review comment must not be null"));
        throwIf(comment.isEmpty(), () -> new InvalidArgumentException("Review comment must not be empty"));
        this.comment = comment;
    }

    public void setStars(int stars) throws InvalidArgumentException {
        throwIf(stars < 1 || stars > 5,  () -> new InvalidArgumentException("Review stars must be within 1 and 5"));
        this.stars = stars;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ReviewData that = (ReviewData) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
