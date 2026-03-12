package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Abonne;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbonneDAO {
    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public boolean insert(Abonne a) throws SQLException {
        String sql = "INSERT INTO ABONNE (nom_abonne,adresse_abonne,date_abonnement,date_entree,nombre_location,email,telephone) VALUES (?,?,?,?,0,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, a.getNomAbonne());
            ps.setString(2, a.getAdresseAbonne());
            ps.setString(3, a.getDateAbonnement().toString());
            ps.setString(4, a.getDateEntree().toString());
            ps.setString(5, a.getEmail().isBlank() ? null : a.getEmail());
            ps.setString(6, a.getTelephone().isBlank() ? null : a.getTelephone());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Abonne a) throws SQLException {
        String sql = "UPDATE ABONNE SET nom_abonne=?,adresse_abonne=?,date_abonnement=?,date_entree=?,email=?,telephone=? WHERE n_abonne=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, a.getNomAbonne());
            ps.setString(2, a.getAdresseAbonne());
            ps.setString(3, a.getDateAbonnement().toString());
            ps.setString(4, a.getDateEntree().toString());
            ps.setString(5, a.getEmail().isBlank() ? null : a.getEmail());
            ps.setString(6, a.getTelephone().isBlank() ? null : a.getTelephone());
            ps.setInt(7, a.getNAbonne());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Abonne> findAll() throws SQLException {
        List<Abonne> list = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ABONNE ORDER BY nom_abonne")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Abonne findById(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT * FROM ABONNE WHERE n_abonne=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? mapRow(rs) : null; }
        }
    }

    public List<Abonne> findAvecQuota() throws SQLException {
        List<Abonne> list = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ABONNE WHERE nombre_location<3 ORDER BY nom_abonne")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Abonne> findAvecEmail() throws SQLException {
        List<Abonne> list = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ABONNE WHERE email IS NOT NULL AND email != '' ORDER BY nom_abonne")) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM LOCATION WHERE n_abonne=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    throw new SQLException("Impossible : cet abonné a des locations en cours.");
            }
        }
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM ABONNE WHERE n_abonne=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        }
    }

    public List<Abonne> search(String kw) throws SQLException {
        List<Abonne> list = new ArrayList<>();
        String sql = "SELECT * FROM ABONNE WHERE nom_abonne LIKE ? OR adresse_abonne LIKE ? OR email LIKE ? OR telephone LIKE ? ORDER BY nom_abonne";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String q = "%" + kw + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q); ps.setString(4, q);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(mapRow(rs)); }
        }
        return list;
    }

    private Abonne mapRow(ResultSet rs) throws SQLException {
        Abonne a = new Abonne();
        a.setNAbonne(rs.getInt("n_abonne"));
        a.setNomAbonne(rs.getString("nom_abonne"));
        a.setAdresseAbonne(rs.getString("adresse_abonne"));
        try { a.setDateAbonnement(java.time.LocalDate.parse(rs.getString("date_abonnement"))); } catch(Exception e) { a.setDateAbonnement(java.time.LocalDate.now()); }
        try { a.setDateEntree(java.time.LocalDate.parse(rs.getString("date_entree"))); } catch(Exception e) { a.setDateEntree(java.time.LocalDate.now()); }
        a.setNombreLocation(rs.getInt("nombre_location"));
        try { a.setEmail(rs.getString("email")); } catch (Exception ignored) {}
        try { a.setTelephone(rs.getString("telephone")); } catch (Exception ignored) {}
        return a;
    }
}
