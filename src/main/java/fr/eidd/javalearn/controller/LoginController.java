package fr.eidd.javalearn.controller;

import fr.eidd.javalearn.model.User;
import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.Session;
import fr.eidd.javalearn.view.Screen;

import java.util.Arrays;
import java.util.Optional;

public class LoginController {

    private final AuthService authService;
    private final NavigationController navigationController;

    public LoginController(AuthService authService, NavigationController navigationController) {
        this.authService = authService;
        this.navigationController = navigationController;
    }

    public void login(String nomUtilisateur, char[] motDePasse) {
        if (nomUtilisateur == null || nomUtilisateur.isBlank() || motDePasse == null || motDePasse.length == 0) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        }

        try {
            Optional<User> utilisateur = authService.login(nomUtilisateur.trim(), motDePasse);
            if (utilisateur.isPresent()) {
                Session.get().setCurrentUser(utilisateur.get());
                navigationController.show(Screen.CHAPTERS);
            } else {
                throw new IllegalArgumentException("Nom d'utilisateur ou mot de passe incorrect.");
            }
        } finally {
            Arrays.fill(motDePasse, '\0');
        }
    }

    public void register(String nomUtilisateur, char[] motDePasse, char[] confirmationMotDePasse) {
        if (nomUtilisateur == null || nomUtilisateur.isBlank() || motDePasse == null || motDePasse.length == 0) {
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        }
        if (!Arrays.equals(motDePasse, confirmationMotDePasse)) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }

        try {
            User nouvelUtilisateur = authService.register(nomUtilisateur.trim(), motDePasse);
            Session.get().setCurrentUser(nouvelUtilisateur);
            navigationController.show(Screen.CHAPTERS);
        } finally {
            Arrays.fill(motDePasse, '\0');
            if (confirmationMotDePasse != null) {
                Arrays.fill(confirmationMotDePasse, '\0');
            }
        }
    }

    public void allerVersInscription() {
        navigationController.show(Screen.REGISTER);
    }

    public void allerVersConnexion() {
        navigationController.show(Screen.LOGIN);
    }

    public void logout() {
        Session.get().setCurrentUser(null);
        navigationController.show(Screen.LOGIN);
    }
}