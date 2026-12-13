package com.boutique.stock.dao;

import com.boutique.stock.model.Vente;
import com.boutique.stock.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestion des ventes avec transaction SQL pour garantir la cohérence du stock.
 */
public class VenteDAO {

    public List<Vente> findAll() throws SQLException {
        return findRecent(0);
    }

    public List<Vente> findRecent(int limit) throws SQLException {
        List<Vente> ventes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT v.id, v.produit_id, p.reference, p.nom AS produit_nom, "
          + "v.quantite, v.prix_total, v.client_nom, v.date_vente "
          + "FROM ventes v "
          + "INNER JOIN produits p ON v.produit_id = p.id "
          + "ORDER BY v.date_vente DESC, v.id DESC"
        );
        if (limit > 0) {
            sql.append(" LIMIT ?");
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            if (limit > 0) {
                stmt.setInt(1, limit);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vente vente = new Vente();
                    vente.setId(rs.getInt("id"));
                    vente.setProduitId(rs.getInt("produit_id"));
                    vente.setProduitReference(rs.getString("reference"));
                    vente.setProduitNom(rs.getString("produit_nom"));
                    vente.setQuantite(rs.getInt("quantite"));
                    vente.setPrixTotal(rs.getBigDecimal("prix_total"));
                    vente.setClientNom(rs.getString("client_nom"));
                    Timestamp ts = rs.getTimestamp("date_vente");
                    if (ts != null) {
                        vente.setDateVente(ts.toLocalDateTime());
                    }
                    ventes.add(vente);
                }
            }
        }
        return ventes;
    }

    /**
     * Enregistre une vente et décrémente automatiquement le stock dans une transaction atomique.
     */
    public void enregistrerVente(int produitId, int quantite, String clientNom) throws SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantity sold must be greater than 0.");
        }

        String selectProduitSql = "SELECT prix_unitaire, quantite_stock FROM produits WHERE id = ? FOR UPDATE";
        String insertVenteSql = "INSERT INTO ventes (produit_id, quantite, prix_total, client_nom) VALUES (?, ?, ?, ?)";
        String updateStockSql = "UPDATE produits SET quantite_stock = quantite_stock - ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal prixUnitaire;
                int stockActuel;

                try (PreparedStatement selectStmt = conn.prepareStatement(selectProduitSql)) {
                    selectStmt.setInt(1, produitId);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Product not found.");
                        }
                        prixUnitaire = rs.getBigDecimal("prix_unitaire");
                        stockActuel = rs.getInt("quantite_stock");
                    }
                }

                if (stockActuel < quantite) {
                    throw new IllegalStateException(
                        "Insufficient stock! Available stock: " + stockActuel + "."
                    );
                }

                BigDecimal prixTotal = prixUnitaire.multiply(BigDecimal.valueOf(quantite));
                String client = (clientNom == null || clientNom.isBlank()) ? "Walk-in Customer" : clientNom.trim();

                try (PreparedStatement insertStmt = conn.prepareStatement(insertVenteSql)) {
                    insertStmt.setInt(1, produitId);
                    insertStmt.setInt(2, quantite);
                    insertStmt.setBigDecimal(3, prixTotal);
                    insertStmt.setString(4, client);
                    insertStmt.executeUpdate();
                }

                try (PreparedStatement updateStmt = conn.prepareStatement(updateStockSql)) {
                    updateStmt.setInt(1, quantite);
                    updateStmt.setInt(2, produitId);
                    updateStmt.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException sqlEx) {
                    throw sqlEx;
                }
                if (ex instanceof RuntimeException runEx) {
                    throw runEx;
                }
                throw new SQLException("Error while recording sale", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public BigDecimal calculateTotalRevenue() throws SQLException {
        String sql = "SELECT COALESCE(SUM(prix_total), 0) FROM ventes";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public int countTotalSales() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ventes";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
