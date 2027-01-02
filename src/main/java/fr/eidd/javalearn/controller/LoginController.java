package fr.eidd.javalearn.controller;

import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.Session;
import fr.eidd.javalearn.view.Screen;

import java.util.Optional;

public class LoginController {

    private final AuthService serviceAuthentification;
    private final NavigationController controleurNavigation;

    public LoginController(AuthService serviceAuthentification, NavigationController controleurNavigation) {
        this.serviceAuthentification = serviceAuthentification;
        this.controleurNavigation = controleurNavigation;
    }

    public boolean seConnecter(String nomUtilisateur, char[] motDePasse) {
        if (nomUtilisateur == null || nomUtilisateur.isBlank() || motDePasse == null || motDePasse.length == 0) {
            return false;
        }

        var utilisateur = serviceAuthentification.login(nomUtilisateur.trim(), motDePasse);
        if (utilisateur.isPresent()) {
            Session.get().setCurrentUser(utilisateur.get());
            if (controleurNavigation != null) {
                controleurNavigation.show(Screen.CHAPTERS);
            }
            return true;
        }
        return false;
    }

    public Optional<String> inscrire(String nomUtilisateur, char[] motDePasse) {
        if (nomUtilisateur == null || nomUtilisateur.isBlank()) {
            return Optional.of("Le nom d'utilisateur est obligatoire.");
        }
        if (motDePasse == null || motDePasse.length < 4) {
            return Optional.of("Le mot de passe doit contenir au moins 4 caractères.");
        }

        try {
            var utilisateur = serviceAuthentification.register(nomUtilisateur.trim(), motDePasse);
            Session.get().setCurrentUser(utilisateur);
            if (controleurNavigation != null) {
                controleurNavigation.show(Screen.CHAPTERS);
            }
            return Optional.empty();
        } catch (IllegalArgumentException erreur) {
            return Optional.of(erreur.getMessage());
        }
    }

    public void allerVersInscription() {
        if (controleurNavigation != null) {
            controleurNavigation.show(Screen.REGISTER);
        }
    }

    public void allerVersConnexion() {
        if (controleurNavigation != null) {
            controleurNavigation.show(Screen.LOGIN);
        }
    }
}