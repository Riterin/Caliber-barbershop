package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Barber;

import java.util.List;
import java.util.Optional;

public class BarberDao {
    private static final String SELECT =
            "SELECT id, full_name, specialization, phone, hire_date::text AS hire_date, "
          + "rating::float8 AS rating FROM barbers";
    private static final RowMapper<Barber> MAP = rs -> new Barber(
            rs.getString("id"), rs.getString("full_name"), rs.getString("specialization"),
            rs.getString("phone"), rs.getString("hire_date"), rs.getDouble("rating"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Barber> findAll() { return db.query(SELECT + " ORDER BY full_name", MAP); }

    public Optional<Barber> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", MAP, id);
    }

    public void insert(Barber b) {
        db.update("INSERT INTO barbers (id, full_name, specialization, phone, hire_date, rating) "
                + "VALUES (?,?,?,?,CAST(? AS DATE),?)",
                b.getId(), b.getFullName(), b.getSpecialization(), b.getPhone(),
                b.getHireDate(), b.getRating());
    }

    public int updateRating(String barberId, double rating) {
        return db.update("UPDATE barbers SET rating = ? WHERE id = ?", rating, barberId);
    }

    public int delete(String id) { return db.update("DELETE FROM barbers WHERE id = ?", id); }
}
