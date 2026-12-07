package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Service;

import java.util.List;
import java.util.Optional;

public class ServiceDao {
    private static final String SELECT =
            "SELECT id, name, description, price::float8 AS price, duration, category FROM services";
    private static final RowMapper<Service> MAP = rs -> new Service(
            rs.getString("id"), rs.getString("name"), rs.getString("description"),
            rs.getDouble("price"), rs.getInt("duration"), rs.getString("category"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Service> findAll() { return db.query(SELECT + " ORDER BY category, name", MAP); }

    public Optional<Service> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", MAP, id);
    }

    public void insert(Service s) {
        db.update("INSERT INTO services (id, name, description, price, duration, category) "
                + "VALUES (?,?,?,?,?,?)",
                s.getId(), s.getName(), s.getDescription(), s.getPrice(), s.getDuration(), s.getCategory());
    }

    public int update(Service s) {
        return db.update("UPDATE services SET name=?, description=?, price=?, duration=?, category=? WHERE id=?",
                s.getName(), s.getDescription(), s.getPrice(), s.getDuration(), s.getCategory(), s.getId());
    }

    public int delete(String id) { return db.update("DELETE FROM services WHERE id = ?", id); }
}
