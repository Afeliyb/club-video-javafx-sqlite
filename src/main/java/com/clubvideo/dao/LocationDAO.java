package com.clubvideo.dao;

import com.clubvideo.database.DatabaseConnection;
import com.clubvideo.model.Location;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {
    private Connection getConn() throws SQLException { return DatabaseConnection.getInstance().getConnection(); }

    public boolean insererLocation(int nAbonne, int nCassette, LocalDate date) throws SQLException {
        // Vérification quota côté Java
        try (PreparedStatement ps=getConn().prepareStatement("SELECT nombre_location FROM ABONNE WHERE n_abonne=?")) {
            ps.setInt(1,nAbonne);
            try(ResultSet rs=ps.executeQuery()){
                if(rs.next()&&rs.getInt(1)>=3)
                    throw new SQLException("Cet abonné a déjà 3 cassettes louées (quota maximum atteint).");
            }
        }
        String sql="INSERT OR REPLACE INTO LOCATION (n_abonne,n_cassette,date_location) VALUES (?,?,?)";
        try (PreparedStatement ps=getConn().prepareStatement(sql)) {
            ps.setInt(1,nAbonne); ps.setInt(2,nCassette); ps.setString(3, date.toString());
            return ps.executeUpdate()>0;
        }
    }

    public boolean enregistrerRetour(int nAbonne, int nCassette) throws SQLException {
        try (PreparedStatement ps=getConn().prepareStatement("DELETE FROM LOCATION WHERE n_abonne=? AND n_cassette=?")) {
            ps.setInt(1,nAbonne); ps.setInt(2,nCassette); return ps.executeUpdate()>0;
        }
    }

    public List<Location> findAll() throws SQLException {
        List<Location> list=new ArrayList<>();
        String sql="SELECT l.n_abonne,l.n_cassette,l.date_location,a.nom_abonne,t.titre FROM LOCATION l JOIN ABONNE a ON a.n_abonne=l.n_abonne JOIN CASSETTE c ON c.n_cassette=l.n_cassette JOIN TITRE t ON t.id_titre=c.id_titre ORDER BY l.date_location DESC";
        try (Statement st=getConn().createStatement(); ResultSet rs=st.executeQuery(sql)) {
            while(rs.next()){
                Location loc=new Location(rs.getInt(1),rs.getInt(2),java.time.LocalDate.parse(rs.getString(3)));
                loc.setNomAbonne(rs.getString(4)); loc.setTitreCassette(rs.getString(5) != null ? rs.getString(5) : ""); list.add(loc);
            }
        }
        return list;
    }

    public List<Location> findByAbonne(int nAbonne) throws SQLException {
        List<Location> list=new ArrayList<>();
        String sql="SELECT l.n_abonne,l.n_cassette,l.date_location,a.nom_abonne,t.titre FROM LOCATION l JOIN ABONNE a ON a.n_abonne=l.n_abonne JOIN CASSETTE c ON c.n_cassette=l.n_cassette JOIN TITRE t ON t.id_titre=c.id_titre WHERE l.n_abonne=?";
        try (PreparedStatement ps=getConn().prepareStatement(sql)) {
            ps.setInt(1,nAbonne);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    Location loc=new Location(rs.getInt(1),rs.getInt(2),java.time.LocalDate.parse(rs.getString(3)));
                    loc.setNomAbonne(rs.getString(4)); loc.setTitreCassette(rs.getString(5) != null ? rs.getString(5) : ""); list.add(loc);
                }
            }
        }
        return list;
    }

    /** Alias pour insererLocation — compatibilité controller */
    public boolean insert(int nAbonne, int nCassette, LocalDate date) throws SQLException {
        return insererLocation(nAbonne, nCassette, date);
    }

    /** Alias pour enregistrerRetour — compatibilité controller */
    public boolean delete(int nAbonne, int nCassette) throws SQLException {
        return enregistrerRetour(nAbonne, nCassette);
    }

}