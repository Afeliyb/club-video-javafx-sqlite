package com.clubvideo.model;

/**
 * Entité représentant un titre de film.
 * Un titre appartient à une seule catégorie.
 * Plusieurs cassettes physiques peuvent correspondre au même titre.
 */
public class Titre {
    private int    idTitre;
    private String titre;
    private String auteur;
    private int    duree;        // en minutes
    private int    idCategorie;
    private String libelleCategorie; // champ calculé pour affichage

    public Titre() {}
    public Titre(int id, String titre, String auteur, int duree, int idCategorie) {
        this.idTitre     = id;
        this.titre       = titre;
        this.auteur      = auteur;
        this.duree       = duree;
        this.idCategorie = idCategorie;
    }

    public int    getIdTitre()                    { return idTitre; }
    public void   setIdTitre(int v)               { this.idTitre = v; }
    public String getTitre()                      { return titre; }
    public void   setTitre(String v)              { this.titre = v; }
    public String getAuteur()                     { return auteur; }
    public void   setAuteur(String v)             { this.auteur = v; }
    public int    getDuree()                      { return duree; }
    public void   setDuree(int v)                 { this.duree = v; }
    public int    getIdCategorie()                { return idCategorie; }
    public void   setIdCategorie(int v)           { this.idCategorie = v; }
    public String getLibelleCategorie()           { return libelleCategorie; }
    public void   setLibelleCategorie(String v)   { this.libelleCategorie = v; }

    public String getDureeFormatted() { return duree + " min"; }

    @Override public String toString() { return titre; }
}
