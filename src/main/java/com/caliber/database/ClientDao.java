package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.Client;

import java.util.List;
import java.util.Optional;

public class ClientDao {
    private static final String SELECT =
            "SELECT id, full_name, phone, email, birth_date::text AS birth_date, "
                    + "first_visit_date::text AS first_visit_date FROM clients";
    private static final RowMapper<Client> MAP = rs -> new Client(
            rs.getString("id"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("birth_date"),
            rs.getString("first_visit_date"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Client> findAll() { return db.query(SELECT + " ORDER BY full_name", MAP); }

    public Optional<Client> findById(String id) {
        return db.queryOne(SELECT + " WHERE id = ?", MAP, id);
    }

    public void insert(Client c) {
        db.update("INSERT INTO clients (id, full_name, phone, email, birth_date, first_visit_date) "
                        + "VALUES (?,?,?,?,CAST(? AS DATE),CAST(? AS DATE))",
                c.getId(), c.getFullName(), c.getPhone(), c.getEmail(),
                c.getBirthDate(), c.getFirstVisitDate());
    }

    public int update(Client c) {
        return db.update("UPDATE clients SET full_name=?, phone=?, email=? WHERE id=?",
                c.getFullName(), c.getPhone(), c.getEmail(), c.getId());
    }

    public int delete(String id) { return db.update("DELETE FROM clients WHERE id = ?", id); }
}