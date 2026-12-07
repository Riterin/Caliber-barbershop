package com.caliber.database;

/**
 * Базовое исключение модуля доступа к БД (непроверяемое).
 * Подклассы соответствуют типам ошибок времени выполнения.
 */
public class DatabaseException extends RuntimeException {
    private final String sqlState;

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
        this.sqlState = (cause instanceof java.sql.SQLException)
                ? ((java.sql.SQLException) cause).getSQLState() : null;
    }

    /** Код SQLSTATE от PostgreSQL (например 23505 — дубликат UNIQUE). */
    public String getSqlState() { return sqlState; }

    /** Нет соединения, неверный пароль, таймаут, сервер недоступен. */
    public static class ConnectionFailed extends DatabaseException {
        public ConnectionFailed(String message, Throwable cause) { super(message, cause); }
    }

    /** Нарушение UNIQUE / FOREIGN KEY / NOT NULL / CHECK. */
    public static class IntegrityViolation extends DatabaseException {
        public IntegrityViolation(String message, Throwable cause) { super(message, cause); }
    }

    /** Синтаксическая ошибка SQL, неизвестная таблица/столбец, неверный тип данных. */
    public static class QueryFailed extends DatabaseException {
        public QueryFailed(String message, Throwable cause) { super(message, cause); }
    }
}
