package fr.eidd.javalearn.service;

import java.util.Optional;

import fr.eidd.javalearn.model.User;

/** Comptes stockes dans ~/.javalearn/users.json, mot de passe hashe + sel. (P3) */
public class JsonAuthService implements AuthService {

    @Override
    public User register(String username, char[] password) {
        // TODO P3 : sel aleatoire (SecureRandom) + hash (SHA-256 ou PBKDF2), sauvegarde JSON
        throw new UnsupportedOperationException("A implementer par P3");
    }

    @Override
    public Optional<User> login(String username, char[] password) {
        // TODO P3
        return Optional.empty();
    }
}
