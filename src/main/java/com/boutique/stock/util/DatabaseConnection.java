package com.boutique.stock.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gère la connexion JDBC à la base de données MySQL à partir de db.properties.
 */
public final class DatabaseConnection {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (input == null) {
                throw new IllegalStateException("Le fichier db.properties est introuvable dans resources.");
            }
            PROPS.load(input);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Impossible de charger db.properties : " + e.getMessage());
        }
    }

    private DatabaseConnection() {
    }

    /**
     * Ouvre et retourne une nouvelle connexion à MySQL.
     */
    public static Connection getConnection() throws SQLException {
        String url = PROPS.getProperty("db.url");
        String user = PROPS.getProperty("db.user");
        String password = PROPS.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Traduit une erreur SQL courante en message clair pour l'utilisateur.
     */
    public static String formatConnectionError(SQLException ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : "";
        if (msg.contains("Communications link failure") || msg.contains("Connection refused")) {
            return "Unable to reach the MySQL server.\n"
                 + "Make sure MySQL is running (System Settings -> MySQL or MySQL Workbench).";
        }
        if (msg.contains("Access denied")) {
            return "Incorrect MySQL username or password.\n"
                 + "Check src/main/resources/db.properties.";
        }
        if (msg.contains("Unknown database")) {
            return "The 'gestion_stock' database does not exist yet.\n"
                 + "Run database/schema.sql in MySQL Workbench first.";
        }
        return "Database error: " + msg;
    }
}
