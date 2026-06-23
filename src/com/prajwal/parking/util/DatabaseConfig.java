package com.prajwal.parking.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public record DatabaseConfig(String url, String username, String password) {
    public static DatabaseConfig load() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                return new DatabaseConfig("jdbc:mysql://localhost:3306/parking_db", "root", "root");
            }
            properties.load(input);
            return new DatabaseConfig(
                    properties.getProperty("db.url", "jdbc:mysql://localhost:3306/parking_db"),
                    properties.getProperty("db.username", "root"),
                    properties.getProperty("db.password", "root")
            );
        } catch (IOException e) {
            return new DatabaseConfig("jdbc:mysql://localhost:3306/parking_db", "root", "root");
        }
    }
}
