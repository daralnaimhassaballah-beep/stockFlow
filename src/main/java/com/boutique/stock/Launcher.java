package com.boutique.stock;

/**
 * Classe de lancement dédiée (évite l'erreur "JavaFX runtime components are missing"
 * lorsque l'on lance le projet directement depuis VS Code ou Eclipse).
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
