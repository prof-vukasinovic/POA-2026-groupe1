package fr.eidd.javalearn.controller;

import java.util.Optional;

import fr.eidd.javalearn.model.User;
import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.Session;
import fr.eidd.javalearn.view.Screen;

/** Connexion et inscription. (P3) */
public class LoginController {

    private final AuthService authService;
    private final NavigationController navigation;

    public LoginController(AuthService authService, NavigationController navigation) {
        this.authService = authService;
        this.navigation = navigation;
    }

    public boolean login(String username, char[] password) {
        Optional<User> user = authService.login(username, password);
        user.ifPresent(u -> {
            Session.get().setCurrentUser(u);
            navigation.show(Screen.CHAPTERS);
        });
        return user.isPresent();
    }

    // TODO P3 : register(...)
}
