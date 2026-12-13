package com.boutique.stock.model;

import java.math.BigDecimal;

/**
 * Représente un article en stock dans la boutique.
 */
public class Produit {

    private int id;
    private String reference;
    private String nom;
    private int categorieId;
    private String categorieNom;
    private BigDecimal prixUnitaire;
    private int quantiteStock;
    private int seuilAlerte;

    public Produit() {
    }

    public Produit(int id, String reference, String nom, int categorieId, String categorieNom,
                   BigDecimal prixUnitaire, int quantiteStock, int seuilAlerte) {
        this.id = id;
        this.reference = reference;
        this.nom = nom;
        this.categorieId = categorieId;
        this.categorieNom = categorieNom;
        this.prixUnitaire = prixUnitaire;
        this.quantiteStock = quantiteStock;
        this.seuilAlerte = seuilAlerte;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(int categorieId) {
        this.categorieId = categorieId;
    }

    public String getCategorieNom() {
        return categorieNom;
    }

    public void setCategorieNom(String categorieNom) {
        this.categorieNom = categorieNom;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    /**
     * Retourne un libellé lisible de l'état du stock pour le tableau.
     */
    public String getStatutStock() {
        if (quantiteStock <= 0) {
            return "Out of stock";
        }
        if (quantiteStock <= seuilAlerte) {
            return "Low stock";
        }
        return "In stock";
    }

    @Override
    public String toString() {
        return reference + " - " + nom + " (" + quantiteStock + " available)";
    }
}
