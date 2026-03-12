package com.clubvideo.model;

import java.time.LocalDate;

/**
 * Entité représentant une cassette physique.
 * Plusieurs cassettes peuvent correspondre au même titre.
 */
public class Cassette {
    private int       nCassette;
    private LocalDate dateAchat;
    private double    prix;
    private int       idTitre;
    private String    titreName;      // champ calculé
    private String    categorieNom;   // champ calculé
    private boolean   disponible;     // non louée = disponible

    public Cassette() {}
    public Cassette(int n, LocalDate dateAchat, double prix, int idTitre) {
        this.nCassette = n;
        this.dateAchat = dateAchat;
        this.prix      = prix;
        this.idTitre   = idTitre;
    }

    public int       getNCassette()               { return nCassette; }
    public void      setNCassette(int v)           { this.nCassette = v; }
    public LocalDate getDateAchat()               { return dateAchat; }
    public void      setDateAchat(LocalDate v)    { this.dateAchat = v; }
    public double    getPrix()                    { return prix; }
    public void      setPrix(double v)            { this.prix = v; }
    public int       getIdTitre()                 { return idTitre; }
    public void      setIdTitre(int v)            { this.idTitre = v; }
    public String    getTitreName()               { return titreName; }
    public void      setTitreName(String v)       { this.titreName = v; }
    public String    getCategorieNom()            { return categorieNom; }
    public void      setCategorieNom(String v)    { this.categorieNom = v; }
    public boolean   isDisponible()               { return disponible; }
    public void      setDisponible(boolean v)     { this.disponible = v; }

    public String getPrixFormatted()     { return String.format("%.0f F CFA", prix * 100); }
    public String getDisponibiliteText() { return disponible ? "Disponible" : "Louée"; }

    @Override public String toString() { return "Cassette #" + nCassette + " — " + titreName; }
}
