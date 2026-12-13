package com.boutique.stock.controller;

import com.boutique.stock.App;
import com.boutique.stock.dao.UtilisateurDAO;
import com.boutique.stock.model.Utilisateur;
import com.boutique.stock.util.DatabaseConnection;
import com.boutique.stock.util.SessionContext;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Contrôleur de l'écran de connexion.
 */
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText() != null ? usernameField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            Optional<Utilisateur> userOpt = utilisateurDAO.authenticate(username, password);
            if (userOpt.isEmpty()) {
                showError("Invalid username or password.");
                return;
            }
            SessionContext.setCurrentUser(userOpt.get());
            App.showMainView();
        } catch (SQLException ex) {
            showError(DatabaseConnection.formatConnectionError(ex));
        } catch (IOException ex) {
            showError("Error loading main screen: " + ex.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
