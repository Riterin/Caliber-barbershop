package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Review;

import java.util.List;

public class ReviewDao {
    private static final String SELECT =
            "SELECT id, client_id, barber_id, appointment_id, rating, comment, "
          + "to_char(review_date, 'YYYY-MM-DD HH24:MI') AS review_date FROM reviews";
    private static final RowMapper<Review> MAP = rs -> new Review(
            rs.getString("id"), rs.getString("client_id"), rs.getString("barber_id"),
            rs.getString("appointment_id"), rs.getInt("rating"),
            rs.getString("comment"), rs.getString("review_date"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Review> findAll() { return db.query(SELECT + " ORDER BY review_date DESC", MAP); }

    public List<Review> findByBarber(String barberId) {
        return db.query(SELECT + " WHERE barber_id = ? ORDER BY review_date DESC", MAP, barberId);
    }

    public void insert(Review r) {
        db.update("INSERT INTO reviews (id, client_id, barber_id, appointment_id, rating, comment, review_date) "
                + "VALUES (?,?,?,?,?,?,CAST(? AS TIMESTAMP))",
                r.getId(), r.getClientId(), r.getBarberId(), r.getAppointmentId(),
                r.getRating(), r.getComment(), r.getReviewDate());
    }

    /** Средний рейтинг мастера, округлённый до 0.1 (0.0, если отзывов нет). */
    public double averageRating(String barberId) {
        return db.query("SELECT COALESCE(ROUND(AVG(rating), 1), 0)::float8 AS avg FROM reviews WHERE barber_id = ?",
                rs -> rs.getDouble("avg"), barberId).get(0);
    }
}
