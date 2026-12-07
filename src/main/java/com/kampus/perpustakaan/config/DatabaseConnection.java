package com.sekolah.perpustakaan.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://172.21.1.5:23306/db_perpustakaan_093?serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", "app_perpus");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "Perpus093!");
        return DriverManager.getConnection(url, user, password);
    }
}
