package fr.eidd.javalearn.service;

import fr.eidd.javalearn.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @TempDir
    Path dossierTemporaire;

    private String ancienUserHome;
    private AuthService serviceAuthentification;

    @BeforeEach
    void initialiser() {
        ancienUserHome = System.getProperty("user.home");
        System.setProperty("user.home", dossierTemporaire.toAbsolutePath().toString());
        serviceAuthentification = new JsonAuthService();
    }

    @AfterEach
    void restaurer() {
        System.setProperty("user.home", ancienUserHome);
    }

    @Test
    void inscriptionEtConnexionReussies() {
        User utilisateurCree = serviceAuthentification.register("salmane", "MotDePasse123".toCharArray());

        assertNotNull(utilisateurCree);
        assertNotNull(utilisateurCree.getId());

        Optional<User> utilisateurConnecte = serviceAuthentification.login("salmane", "MotDePasse123".toCharArray());

        assertTrue(utilisateurConnecte.isPresent());
        assertEquals(utilisateurCree.getId(), utilisateurConnecte.get().getId());
    }

    @Test
    void inscriptionRefuseNomUtilisateurExistant() {
        serviceAuthentification.register("salmane", "MotDePasse123".toCharArray());

        assertThrows(
                IllegalArgumentException.class,
                () -> serviceAuthentification.register("Salmane", "AutreMotDePasse".toCharArray())
        );
    }

    @Test
    void connexionEchoueSiMauvaisMotDePasse() {
        serviceAuthentification.register("salmane", "MotDePasse123".toCharArray());

        Optional<User> resultat = serviceAuthentification.login("salmane", "MauvaisMotDePasse".toCharArray());

        assertTrue(resultat.isEmpty());
    }

    @Test
    void connexionEchoueSiUtilisateurInconnu() {
        Optional<User> resultat = serviceAuthentification.login("inconnu", "MotDePasse123".toCharArray());

        assertTrue(resultat.isEmpty());
    }
}