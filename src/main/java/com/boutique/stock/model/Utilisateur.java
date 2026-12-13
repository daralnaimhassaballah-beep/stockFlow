package com.boutique.stock.model;

/**
 * Représente un utilisateur connecté à l'application.
 */
public class Utilisateur {

    private int id;
    private String username;
    private String nomComplet;
    private String role;

    public Utilisateur() {
    }

    public Utilisateur(int id, String username, String nomComplet, String role) {
        this.id = id;
        this.username = username;
        this.nomComplet = nomComplet;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
