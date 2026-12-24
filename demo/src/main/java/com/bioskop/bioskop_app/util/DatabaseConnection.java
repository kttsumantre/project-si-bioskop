package com.bioskop.bioskop_app.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Properties CONFIG = load();
    private DatabaseConnection() { }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return p;
    }
    private static String get(String key) { return System.getProperty(key, CONFIG.getProperty(key, "")); }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(get("db.url"), get("db.user"), get("db.password"));
    }
}
