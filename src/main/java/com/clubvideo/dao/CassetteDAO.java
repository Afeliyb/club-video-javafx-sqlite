package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Cassette;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CassetteDAO {
    private Connection getConn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public boolean insert(Cassette c) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("INSERT INTO CASSETTE (date_achat,prix,id_titre) VALUES (?,?,?)")) {
            ps.setString(1, c.getDateAchat() != null ? c.getDateAchat().toString() : java.time.LocalDate.now().toString()); ps.setDouble(2,c.getPrix()); ps.setInt(3,c.getIdTitre());
            return ps.executeUpdate()>0;
        }
    }

    public List<Cassette> findAll() throws SQLException {
        List<Cassette> list = new ArrayList<>();
        String sql = "SELECT c.n_cassette,c.date_achat,c.prix,c.id_titre,t.titre,cat.libelle,(CASE WHEN l.n_cassette IS NULL THEN 1 ELSE 0 END) AS dispo FROM CASSETTE c JOIN TITRE t ON t.id_titre=c.id_titre JOIN CATEGORIE cat ON cat.id_categorie=t.id_categorie LEFT JOIN LOCATION l ON l.n_cassette=c.n_cassette ORDER BY c.n_cassette";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Cassette cas = new Cassette(rs.getInt(1), parseDate(rs.getString(2)), rs.getDouble(3), rs.getInt(4));
                cas.setTitreName(rs.getString(5)); cas.setCategorieNom(rs.getString(6)); cas.setDisponible(rs.getInt(7)==1);
                list.add(cas);
            }
        }
        return list;
    }

    public List<Cassette> findDisponibles() throws SQLException {
        List<Cassette> list = new ArrayList<>();
        String sql = "SELECT c.n_cassette,c.date_achat,c.prix,c.id_titre,t.titre FROM CASSETTE c JOIN TITRE t ON t.id_titre=c.id_titre WHERE c.n_cassette NOT IN (SELECT n_cassette FROM LOCATION) ORDER BY t.titre";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Cassette cas = new Cassette(rs.getInt(1), parseDate(rs.getString(2)), rs.getDouble(3), rs.getInt(4));
                cas.setTitreName(rs.getString(5)); cas.setDisponible(true); list.add(cas);
            }
        }
        return list;
    }

    public boolean update(Cassette c) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("UPDATE CASSETTE SET date_achat=?,prix=?,id_titre=? WHERE n_cassette=?")) {
            ps.setString(1, c.getDateAchat() != null ? c.getDateAchat().toString() : java.time.LocalDate.now().toString()); ps.setDouble(2,c.getPrix()); ps.setInt(3,c.getIdTitre()); ps.setInt(4,c.getNCassette());
            return ps.executeUpdate()>0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM LOCATION WHERE n_cassette=?")) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){if(rs.next()&&rs.getInt(1)>0) throw new SQLException("Impossible : cette cassette est actuellement louée.");}
        }
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM CASSETTE WHERE n_cassette=?")) { ps.setInt(1,id); return ps.executeUpdate()>0; }
    }

    private java.time.LocalDate parseDate(String s) {
        try { return (s != null && !s.isEmpty()) ? java.time.LocalDate.parse(s) : java.time.LocalDate.now(); }
        catch (Exception e) { return java.time.LocalDate.now(); }
    }
}