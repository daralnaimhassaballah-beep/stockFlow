package com.boutique.stock;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Point d'entrée principal de l'application JavaFX StockFlow.
 */
public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("StockFlow — Inventory & Store Management");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(580);
        showLoginView();
        primaryStage.show();
    }

    public static void showLoginView() throws IOException {
        setScene("/fxml/login-view.fxml", 920, 580);
        primaryStage.centerOnScreen();
    }

    public static void showMainView() throws IOException {
        setScene("/fxml/main-view.fxml", 1180, 740);
        primaryStage.centerOnScreen();
    }

    private static void setScene(String fxmlPath, double width, double height) throws IOException {
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(App.class.getResource(fxmlPath)));
        Parent root = loader.load();
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(
            Objects.requireNonNull(App.class.getResource("/css/styles.css")).toExternalForm()
        );
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
