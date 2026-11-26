package fr.eidd.javalearn.service;

import fr.eidd.javalearn.model.User;

/** Utilisateur connecte, accessible partout. Pattern Singleton. (P3) */
public final class Session {

    private static final Session INSTANCE = new Session();

    private User currentUser;

    private Session() { }

    public static Session get() {
        return INSTANCE;
    }

    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }
    public boolean isLoggedIn() { return currentUser != null; }
    public void logout() { currentUser = null; }
}
