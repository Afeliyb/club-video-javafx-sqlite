package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Utilisateur;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;

public class UtilisateurDAO {

    /**
     * Authentifie un utilisateur.
     * Le mot de passe est haché en SHA-256 côté Java (SQLite n'a pas SHA2()).
     */
    public Utilisateur authentifier(String login, String motDePasse) throws SQLException {
        String hash = sha256(motDePasse);
        String sql = "SELECT * FROM UTILISATEUR WHERE login = ? AND mot_de_passe = ?";
        try (PreparedStatement ps = DatabaseConnection.getInstance().getConnection().prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, hash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                        rs.getInt("id_user"),
                        rs.getString("login"),
                        rs.getString("mot_de_passe"),
                        rs.getString("role")
                    );
                }
            }
        }
        return null;
    }

    /** Calcule le hash SHA-256 d'une chaîne. */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 non disponible", e);
        }
    }
}
