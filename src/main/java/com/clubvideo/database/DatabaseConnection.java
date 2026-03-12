package com.clubvideo.database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton de connexion SQLite embarquée.
 * La base de données est stockée dans :
 *   Windows : C:\Users\<user>\AppData\Roaming\ClubVideoESGIS\club_video.db
 *   Mac/Linux : ~/.clubvideo/club_video.db
 * Elle est créée et peuplée automatiquement au premier lancement.
 */
public class DatabaseConnection {

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        String dbPath = getDbPath();
        boolean isNew = !new File(dbPath).exists();
        try {
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            // Active les clés étrangères (désactivées par défaut dans SQLite)
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            System.out.println("[DB] SQLite connecté : " + dbPath);
            if (isNew) {
                System.out.println("[DB] Première ouverture - initialisation de la base...");
                DatabaseInit.initialize(connection);
                System.out.println("[DB] Base initialisée avec succès.");
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver SQLite introuvable : " + e.getMessage());
        }
    }

    public static DatabaseConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() { return connection; }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] SQLite fermé.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Erreur fermeture : " + e.getMessage());
        }
    }

    public static boolean testConnection() {
        try { getInstance(); return true; } catch (SQLException e) { return false; }
    }

    /** Retourne le chemin du fichier .db selon l'OS */
    public static String getDbPath() {
        String os = System.getProperty("os.name").toLowerCase();
        String dir;
        if (os.contains("win")) {
            dir = System.getenv("APPDATA") + File.separator + "ClubVideoESGIS";
        } else {
            dir = System.getProperty("user.home") + File.separator + ".clubvideo";
        }
        new File(dir).mkdirs();
        return dir + File.separator + "club_video.db";
    }
}
