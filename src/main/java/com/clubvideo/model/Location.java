package com.clubvideo.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Entité représentant une location (association ABONNE <-> CASSETTE).
 * Clé primaire composite : (nAbonne, nCassette).
 * On ne garde que la DERNIÈRE date de location pour un abonné et une cassette donnée.
 */
public class Location {
    private int       nAbonne;
    private int       nCassette;
    private LocalDate dateLocation;

    // Champs calculés pour affichage
    private String nomAbonne;
    private String titreCassette;

    public Location() {}
    public Location(int nAbonne, int nCassette, LocalDate dateLocation) {
        this.nAbonne      = nAbonne;
        this.nCassette    = nCassette;
        this.dateLocation = dateLocation;
    }

    public int       getNAbonne()                { return nAbonne; }
    public void      setNAbonne(int v)           { this.nAbonne = v; }
    public int       getNCassette()              { return nCassette; }
    public void      setNCassette(int v)         { this.nCassette = v; }
    public LocalDate getDateLocation()           { return dateLocation; }
    public void      setDateLocation(LocalDate v){ this.dateLocation = v; }
    public String    getNomAbonne()              { return nomAbonne; }
    public void      setNomAbonne(String v)      { this.nomAbonne = v; }
    public String    getTitreCassette()          { return titreCassette; }
    public void      setTitreCassette(String v)  { this.titreCassette = v; }

    /** Nombre de jours depuis la location. */
    public int getJoursEcoules() {
        if (dateLocation == null) return 0;
        return (int) ChronoUnit.DAYS.between(dateLocation, LocalDate.now());
    }

    public String getJoursText() { return getJoursEcoules() + "j"; }

    @Override public String toString() {
        return "Location[ab=" + nAbonne + ", cas=" + nCassette + ", date=" + dateLocation + "]";
    }
}
