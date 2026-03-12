package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Categorie;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {
    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    public boolean insert(Categorie cat) throws SQLException {
        String sql = "INSERT INTO CATEGORIE (libelle) VALUES (?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, cat.getLibelleCategorie());
            return ps.executeUpdate() > 0;
        }
    }
    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT id_categorie, libelle FROM CATEGORIE ORDER BY libelle";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new Categorie(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
    public Categorie findById(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT * FROM CATEGORIE WHERE id_categorie=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Categorie(rs.getInt(1), rs.getString(2)) : null;
            }
        }
    }
    public boolean update(Categorie cat) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("UPDATE CATEGORIE SET libelle=? WHERE id_categorie=?")) {
            ps.setString(1, cat.getLibelleCategorie()); ps.setInt(2, cat.getIdCategorie());
            return ps.executeUpdate() > 0;
        }
    }
    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM TITRE WHERE id_categorie=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0)
                    throw new SQLException("Impossible : des titres utilisent cette catégorie.");
            }
        }
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM CATEGORIE WHERE id_categorie=?")) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        }
    }
    public List<Categorie> search(String kw) throws SQLException {
        List<Categorie> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement("SELECT * FROM CATEGORIE WHERE libelle LIKE ? ORDER BY libelle")) {
            ps.setString(1, "%" + kw + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new Categorie(rs.getInt(1), rs.getString(2)));
            }
        }
        return list;
    }
    public int countTitres(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM TITRE WHERE id_categorie=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
        }
    }
}
