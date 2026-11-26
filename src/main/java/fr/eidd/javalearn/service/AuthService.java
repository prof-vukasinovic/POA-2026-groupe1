package fr.eidd.javalearn.service;

import java.util.Optional;

import fr.eidd.javalearn.model.User;

/** Gestion des comptes (P3). char[] pour pouvoir effacer le mot de passe apres usage. */
public interface AuthService {

    /** @throws IllegalArgumentException si le nom est deja pris */
    User register(String username, char[] password);

    Optional<User> login(String username, char[] password);
}
