package com.boutique.stock.dao;

import com.boutique.stock.model.Utilisateur;
import com.boutique.stock.util.DatabaseConnection;
import com.boutique.stock.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Accès aux données de la table utilisateurs.
 */
public class UtilisateurDAO {

    public Optional<Utilisateur> authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id, username, nom_complet, role FROM utilisateurs "
                   + "WHERE username = ? AND password_hash = ?";
        String hash = PasswordUtil.sha256(plainPassword);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username.trim());
            stmt.setString(2, hash);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Utilisateur user = new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("nom_complet"),
                        rs.getString("role")
                    );
                    return Optional.of(user);
                }
            }
        }
        return Optional.empty();
    }
}
