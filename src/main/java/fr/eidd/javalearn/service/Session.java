package fr.eidd.javalearn.service;

import fr.eidd.javalearn.model.User;

public class Session {

    private static Session instance;
    private User utilisateurActuel;

    private Session() {
    }

    public static Session get() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public User getCurrentUser() {
        return utilisateurActuel;
    }

    public void setCurrentUser(User utilisateurActuel) {
        this.utilisateurActuel = utilisateurActuel;
    }

    public boolean isLoggedIn() {
        return this.utilisateurActuel != null;
    }

    public void logout() {
        this.utilisateurActuel = null;
    }
}