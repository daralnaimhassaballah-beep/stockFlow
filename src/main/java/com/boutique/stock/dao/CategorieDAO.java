package com.boutique.stock.dao;

import com.boutique.stock.model.Categorie;
import com.boutique.stock.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Opérations CRUD sur la table categories.
 */
public class CategorieDAO {

    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT id, nom, description FROM categories ORDER BY nom ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Categorie(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("description")
                ));
            }
        }
        return list;
    }

    public void insert(Categorie categorie) throws SQLException {
        String sql = "INSERT INTO categories (nom, description) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categorie.getNom().trim());
            stmt.setString(2, categorie.getDescription() != null ? categorie.getDescription().trim() : "");
            stmt.executeUpdate();
        }
    }

    public void update(Categorie categorie) throws SQLException {
        String sql = "UPDATE categories SET nom = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categorie.getNom().trim());
            stmt.setString(2, categorie.getDescription() != null ? categorie.getDescription().trim() : "");
            stmt.setInt(3, categorie.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
