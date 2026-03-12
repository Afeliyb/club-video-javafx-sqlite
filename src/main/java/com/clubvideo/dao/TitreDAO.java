package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Titre;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.ArrayList;
import java.util.List;

public class TitreDAO {
    private Connection getConn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public boolean insert(Titre t) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("INSERT INTO TITRE (titre,auteur,duree,id_categorie) VALUES (?,?,?,?)")) {
            ps.setString(1,t.getTitre()); ps.setString(2,t.getAuteur()); ps.setInt(3,t.getDuree()); ps.setInt(4,t.getIdCategorie());
            return ps.executeUpdate()>0;
        }
    }

    public List<Titre> findAll() throws SQLException {
        List<Titre> list = new ArrayList<>();
        String sql = "SELECT t.id_titre,t.titre,t.auteur,t.duree,t.id_categorie,c.libelle FROM TITRE t JOIN CATEGORIE c ON c.id_categorie=t.id_categorie ORDER BY t.titre";
        try (Statement st = getConn().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Titre ti = new Titre(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getInt(5));
                ti.setLibelleCategorie(rs.getString(6)); list.add(ti);
            }
        }
        return list;
    }

    public Titre findById(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT t.*,c.libelle FROM TITRE t JOIN CATEGORIE c ON c.id_categorie=t.id_categorie WHERE t.id_titre=?")) {
            ps.setInt(1,id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) { Titre ti=new Titre(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getInt(5)); ti.setLibelleCategorie(rs.getString(6)); return ti; }
            }
        }
        return null;
    }

    public boolean update(Titre t) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("UPDATE TITRE SET titre=?,auteur=?,duree=?,id_categorie=? WHERE id_titre=?")) {
            ps.setString(1,t.getTitre()); ps.setString(2,t.getAuteur()); ps.setInt(3,t.getDuree()); ps.setInt(4,t.getIdCategorie()); ps.setInt(5,t.getIdTitre());
            return ps.executeUpdate()>0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM CASSETTE WHERE id_titre=?")) {
            ps.setInt(1,id);
            try (ResultSet rs = ps.executeQuery()) { if(rs.next()&&rs.getInt(1)>0) throw new SQLException("Impossible : des cassettes utilisent ce titre."); }
        }
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM TITRE WHERE id_titre=?")) { ps.setInt(1,id); return ps.executeUpdate()>0; }
    }

    public List<Titre> search(String kw) throws SQLException {
        List<Titre> list = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement("SELECT t.*,c.libelle FROM TITRE t JOIN CATEGORIE c ON c.id_categorie=t.id_categorie WHERE t.titre LIKE ? OR t.auteur LIKE ? ORDER BY t.titre")) {
            ps.setString(1,"%"+kw+"%"); ps.setString(2,"%"+kw+"%");
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) { Titre ti=new Titre(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getInt(4),rs.getInt(5)); ti.setLibelleCategorie(rs.getString(6)); list.add(ti); }
            }
        }
        return list;
    }

    public int countCassettes(int id) throws SQLException {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT COUNT(*) FROM CASSETTE WHERE id_titre=?")) {
            ps.setInt(1,id); try(ResultSet rs=ps.executeQuery()){return rs.next()?rs.getInt(1):0;}
        }
    }
}
