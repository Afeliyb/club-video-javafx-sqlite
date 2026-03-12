package com.clubvideo.model;

/**
 * Entité représentant un utilisateur du système (authentification).
 */
public class Utilisateur {
    private int    idUser;
    private String login;
    private String motDePasse;
    private String role;

    public Utilisateur() {}
    public Utilisateur(int id, String login, String motDePasse, String role) {
        this.idUser     = id;
        this.login      = login;
        this.motDePasse = motDePasse;
        this.role       = role;
    }

    public int    getIdUser()              { return idUser; }
    public void   setIdUser(int v)         { this.idUser = v; }
    public String getLogin()               { return login; }
    public void   setLogin(String v)       { this.login = v; }
    public String getMotDePasse()          { return motDePasse; }
    public void   setMotDePasse(String v)  { this.motDePasse = v; }
    public String getRole()               { return role; }
    public void   setRole(String v)       { this.role = v; }

    @Override public String toString() { return login + " (" + role + ")"; }
}
