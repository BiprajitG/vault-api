package com.vault.app.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlite:vault.db";
    private static final String SCHEMA = "db/schema.sql";
    private static final String PRAGMA_FOREIGN_KEYS = "PRAGMA foreign_keys=ON";

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        connection.createStatement().execute(PRAGMA_FOREIGN_KEYS);
        return connection;
    }

    public void createTable() throws SQLException, IOException {
        String schema = Files.readString(Path.of(SCHEMA));

        try(Connection connection = getConnection()){
            
            String[] statements = schema.split(";");

            for (String statement : statements) {
                if (!statement.trim().isEmpty()) {
                    connection.createStatement().execute(statement);
                }
            }
        }
    }
}
