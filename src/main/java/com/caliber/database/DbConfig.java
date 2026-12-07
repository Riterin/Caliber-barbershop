package com.caliber.database;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Настройки подключения: db.properties или переменные окружения. Пароль в коде не хранится. */
final class DbConfig {
    final String url;
    final String user;
    final String password;
    final int connectTimeoutSec;

    private DbConfig(String url, String user, String password, int timeout) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.connectTimeoutSec = timeout;
    }

    static DbConfig load() {
        Properties p = new Properties();
        File file = new File(System.getProperty("caliber.db.config", "db.properties"));
        String source = "файл не найден: " + file.getAbsolutePath();
        try {
            if (file.exists()) {
                source = "файл найден: " + file.getAbsolutePath();
                try (Reader r = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    p.load(r);
                }
            } else {
                try (InputStream in = DbConfig.class.getResourceAsStream("/db.properties")) {
                    if (in != null) {
                        p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                        source = "ресурс classpath /db.properties";
                    } else {
                        source += " (и в classpath его нет)";
                    }
                }
            }
        } catch (IOException e) {
            throw new DatabaseException("Не удалось прочитать db.properties", e);
        }

        String url = pick("CALIBER_DB_URL", p, "db.url", "jdbc:postgresql://localhost:5432/caliber");
        String user = pick("CALIBER_DB_USER", p, "db.user", null);
        String password = pick("CALIBER_DB_PASSWORD", p, "db.password", null);
        int timeout = Integer.parseInt(pick(null, p, "db.connectTimeoutSec", "5"));

        if (user == null || password == null) {
            throw new DatabaseException.ConnectionFailed(
                    "Не заданы " + (user == null ? "db.user " : "") + (password == null ? "db.password " : "")
                            + "(" + source + "). Рабочая папка: " + new File("").getAbsolutePath(), null);
        }
        return new DbConfig(url, user, password, timeout);
    }

    private static String pick(String env, Properties p, String key, String def) {
        if (env != null) {
            String v = System.getenv(env);
            if (v != null && !v.isEmpty()) return v;
        }
        String v = p.getProperty(key);
        return (v != null && !v.trim().isEmpty()) ? v.trim() : def;
    }
}