package com.boutique.stock.util;

import com.boutique.stock.model.Utilisateur;

/**
 * Conserve l'utilisateur connecté pendant toute la session de l'application.
 */
public final class SessionContext {

    private static Utilisateur currentUser;

    private SessionContext() {
    }

    public static Utilisateur getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(Utilisateur user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }
}
