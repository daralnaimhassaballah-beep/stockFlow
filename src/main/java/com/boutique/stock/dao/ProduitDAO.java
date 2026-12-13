package com.boutique.stock.dao;

import com.boutique.stock.model.Produit;
import com.boutique.stock.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Opérations CRUD, recherche et statistiques sur la table produits.
 */
public class ProduitDAO {

    private static final String BASE_SELECT =
        "SELECT p.id, p.reference, p.nom, p.categorie_id, c.nom AS categorie_nom, "
      + "p.prix_unitaire, p.quantite_stock, p.seuil_alerte "
      + "FROM produits p "
      + "INNER JOIN categories c ON p.categorie_id = c.id ";

    public List<Produit> findAll() throws SQLException {
        return search("", null);
    }

    public List<Produit> search(String keyword, Integer categorieId) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (LOWER(p.nom) LIKE ? OR LOWER(p.reference) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (categorieId != null && categorieId > 0) {
            sql.append("AND p.categorie_id = ? ");
            params.add(categorieId);
        }
        sql.append("ORDER BY p.id DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produits.add(mapRow(rs));
                }
            }
        }
        return produits;
    }

    public List<Produit> findLowStockProducts() throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE p.quantite_stock <= p.seuil_alerte ORDER BY p.quantite_stock ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                produits.add(mapRow(rs));
            }
        }
        return produits;
    }

    public void insert(Produit produit) throws SQLException {
        String sql = "INSERT INTO produits (reference, nom, categorie_id, prix_unitaire, quantite_stock, seuil_alerte) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            bindProduitParams(stmt, produit);
            stmt.executeUpdate();
        }
    }

    public void update(Produit produit) throws SQLException {
        String sql = "UPDATE produits SET reference = ?, nom = ?, categorie_id = ?, "
                   + "prix_unitaire = ?, quantite_stock = ?, seuil_alerte = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            bindProduitParams(stmt, produit);
            stmt.setInt(7, produit.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM produits WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public int countTotal() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produits";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countLowStock() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produits WHERE quantite_stock <= seuil_alerte";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal calculateTotalStockValue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(prix_unitaire * quantite_stock), 0) FROM produits";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private void bindProduitParams(PreparedStatement stmt, Produit produit) throws SQLException {
        stmt.setString(1, produit.getReference().trim().toUpperCase());
        stmt.setString(2, produit.getNom().trim());
        stmt.setInt(3, produit.getCategorieId());
        stmt.setBigDecimal(4, produit.getPrixUnitaire());
        stmt.setInt(5, produit.getQuantiteStock());
        stmt.setInt(6, produit.getSeuilAlerte());
    }

    private Produit mapRow(ResultSet rs) throws SQLException {
        return new Produit(
            rs.getInt("id"),
            rs.getString("reference"),
            rs.getString("nom"),
            rs.getInt("categorie_id"),
            rs.getString("categorie_nom"),
            rs.getBigDecimal("prix_unitaire"),
            rs.getInt("quantite_stock"),
            rs.getInt("seuil_alerte")
        );
    }
}
