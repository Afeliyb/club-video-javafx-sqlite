package com.clubvideo.model;

/**
 * Entité représentant une catégorie de cassettes (Action, Comédie, etc.).
 */
public class Categorie {
    private int    idCategorie;
    private String libelleCategorie;

    public Categorie() {}
    public Categorie(int id, String libelle) {
        this.idCategorie      = id;
        this.libelleCategorie = libelle;
    }

    public int    getIdCategorie()              { return idCategorie; }
    public void   setIdCategorie(int v)         { this.idCategorie = v; }
    public String getLibelleCategorie()         { return libelleCategorie; }
    public void   setLibelleCategorie(String v) { this.libelleCategorie = v; }

    @Override public String toString() { return libelleCategorie; }
}
