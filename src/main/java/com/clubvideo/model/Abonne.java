package com.clubvideo.model;

import java.time.LocalDate;

public class Abonne {
    private int       nAbonne;
    private String    nomAbonne;
    private String    adresseAbonne;
    private LocalDate dateAbonnement;
    private LocalDate dateEntree;
    private int       nombreLocation;
    private String    email;
    private String    telephone;

    public Abonne() {}

    public int       getNAbonne()                   { return nAbonne; }
    public void      setNAbonne(int v)              { this.nAbonne = v; }
    public String    getNomAbonne()                 { return nomAbonne; }
    public void      setNomAbonne(String v)         { this.nomAbonne = v; }
    public String    getAdresseAbonne()             { return adresseAbonne; }
    public void      setAdresseAbonne(String v)     { this.adresseAbonne = v; }
    public LocalDate getDateAbonnement()            { return dateAbonnement; }
    public void      setDateAbonnement(LocalDate v) { this.dateAbonnement = v; }
    public LocalDate getDateEntree()                { return dateEntree; }
    public void      setDateEntree(LocalDate v)     { this.dateEntree = v; }
    public int       getNombreLocation()            { return nombreLocation; }
    public void      setNombreLocation(int v)       { this.nombreLocation = v; }
    public String    getEmail()                     { return email != null ? email : ""; }
    public void      setEmail(String v)             { this.email = v; }
    public String    getTelephone()                 { return telephone != null ? telephone : ""; }
    public void      setTelephone(String v)         { this.telephone = v; }

    public boolean peutLouer()      { return nombreLocation < 3; }
    public String  getQuotaText()   { return nombreLocation + "/3"; }
    public int     getQuotaRestant(){ return 3 - nombreLocation; }

    public boolean hasEmail() { return email != null && !email.isBlank(); }

    @Override public String toString() { return nAbonne + " — " + nomAbonne; }
}
