package com.caliber.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Единая точка доступа к PostgreSQL.
 *  - соединения создаются из db.properties / переменных окружения;
 *  - все запросы параметризованные (PreparedStatement) — защита от SQL-инъекций;
 *  - транзакции: inTransaction(...) с commit/rollback;
 *  - SQLException преобразуется в DatabaseException по коду SQLSTATE.
 */
public final class DatabaseManager {
    private static final Logger LOG = Logger.getLogger(DatabaseManager.class.getName());
    private static DatabaseManager instance;

    private final DbConfig config;

    private DatabaseManager() {
        this.config = DbConfig.load();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    @FunctionalInterface
    public interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    @FunctionalInterface
    public interface TxWork<T> { T run(Connection c) throws SQLException; }

    // ---------- соединение ----------
    public Connection getConnection() {
        Properties props = new Properties();
        props.setProperty("user", config.user);
        props.setProperty("password", config.password);
        props.setProperty("connectTimeout", String.valueOf(config.connectTimeoutSec));
        try {
            return DriverManager.getConnection(config.url, props);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    public boolean testConnection() {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            return st.execute("SELECT 1");
        } catch (DatabaseException | SQLException e) {
            LOG.log(Level.WARNING, "Проверка соединения не прошла", e);
            return false;
        }
    }

    /** Создаёт таблицы из ресурса /com/caliber/schema.sql (если их ещё нет). */
    public void initSchema() {
        try (InputStream in = DatabaseManager.class.getResourceAsStream("/com/caliber/schema.sql")) {
            if (in == null) throw new DatabaseException("Не найден ресурс schema.sql", null);
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection c = getConnection(); Statement st = c.createStatement()) {
                st.execute(sql);
            }
        } catch (IOException e) {
            throw new DatabaseException("Не удалось прочитать schema.sql", e);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    // ---------- запросы ----------
    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection c = getConnection()) {
            return query(c, sql, mapper, params);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> list = query(sql, mapper, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    /** INSERT / UPDATE / DELETE. Возвращает число изменённых строк. */
    public int update(String sql, Object... params) {
        try (Connection c = getConnection()) {
            return update(c, sql, params);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    // варианты для работы внутри транзакции (чужое соединение)
    public <T> List<T> query(Connection c, String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) result.add(mapper.map(rs));
                return result;
            }
        }
    }

    public int update(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    /** Выполняет работу в одной транзакции: commit при успехе, rollback при ошибке. */
    public <T> T inTransaction(TxWork<T> work) {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException e) {
                rollbackQuietly(c);
                throw translate(e);
            } catch (RuntimeException e) {
                rollbackQuietly(c);
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    // ---------- служебное ----------
    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private static void rollbackQuietly(Connection c) {
        try {
            c.rollback();
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Rollback не выполнен", ex);
        }
    }

    /** Преобразование SQLSTATE в типизированное исключение. */
    static DatabaseException translate(SQLException e) {
        String s = e.getSQLState() == null ? "" : e.getSQLState();
        LOG.log(Level.WARNING, "SQL ошибка [" + s + "]: " + e.getMessage());
        if (s.startsWith("08") || s.startsWith("28") || s.startsWith("53") || s.startsWith("57")) {
            return new DatabaseException.ConnectionFailed("Нет соединения с БД: " + e.getMessage(), e);
        }
        if (s.startsWith("23")) {
            return new DatabaseException.IntegrityViolation("Нарушение ограничения БД: " + e.getMessage(), e);
        }
        if (s.startsWith("42") || s.startsWith("22")) {
            return new DatabaseException.QueryFailed("Ошибка SQL-запроса: " + e.getMessage(), e);
        }
        return new DatabaseException(e.getMessage(), e);
    }
}
