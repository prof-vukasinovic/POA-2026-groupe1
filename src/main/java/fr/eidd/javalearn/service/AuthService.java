package fr.eidd.javalearn.service;

import fr.eidd.javalearn.model.User;
import java.util.Optional;

public interface AuthService {
    User register(String nomUtilisateur, char[] motDePasse);
    Optional<User> login(String nomUtilisateur, char[] motDePasse);
}