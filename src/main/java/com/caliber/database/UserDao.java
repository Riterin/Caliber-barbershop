package com.caliber.database;

import com.caliber.database.DatabaseManager.RowMapper;
import com.caliber.models.User;

import java.util.List;
import java.util.Optional;

public class UserDao {
    private static final String COLS =
            "id, login, password, full_name, phone, email, role, barber_id";
    private static final RowMapper<User> MAP = rs -> new User(
            rs.getString("id"),
            rs.getString("login"),
            rs.getString("password"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("role"),
            rs.getString("barber_id"));

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<User> findAll() {
        return db.query("SELECT " + COLS + " FROM users ORDER BY login", MAP);
    }

    public Optional<User> findByLogin(String login) {
        return db.queryOne("SELECT " + COLS + " FROM users WHERE login = ?", MAP, login);
    }

    public Optional<User> authenticate(String login, String password) {
        return db.queryOne("SELECT " + COLS + " FROM users WHERE login = ? AND password = ?",
                MAP, login, password);
    }

    public void insert(User u) {
        db.update("INSERT INTO users (" + COLS + ") VALUES (?,?,?,?,?,?,?,?)",
                u.getId(), u.getLogin(), u.getPassword(), u.getFullName(),
                u.getPhone(), u.getEmail(), u.getRole(), u.getBarberId());
    }

    public int update(User u) {
        return db.update("UPDATE users SET password=?, full_name=?, phone=?, email=?, "
                        + "role=?, barber_id=? WHERE id=?",
                u.getPassword(), u.getFullName(), u.getPhone(), u.getEmail(),
                u.getRole(), u.getBarberId(), u.getId());
    }

    public int deleteByLogin(String login) {
        return db.update("DELETE FROM users WHERE login = ?", login);
    }
}