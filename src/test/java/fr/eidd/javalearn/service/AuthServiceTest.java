package fr.eidd.javalearn.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService serviceAuthentification;

    @BeforeEach
    void initialiser() {
        serviceAuthentification = new JsonAuthService();
    }

    private String genererPseudoUnique() {
        return "test_user_" + UUID.randomUUID();
    }

    @Test
    void inscriptionEtConnexionReussies() {
        var pseudo = genererPseudoUnique();
        var utilisateurCree = serviceAuthentification.register(pseudo, "MotDePasse123".toCharArray());

        assertNotNull(utilisateurCree);
        assertNotNull(utilisateurCree.getId());

        var utilisateurConnecte = serviceAuthentification.login(pseudo, "MotDePasse123".toCharArray());

        assertTrue(utilisateurConnecte.isPresent());
        assertEquals(utilisateurCree.getId(), utilisateurConnecte.get().getId());
    }

    @Test
    void inscriptionRefuseNomUtilisateurExistant() {
        var pseudo = genererPseudoUnique();
        serviceAuthentification.register(pseudo, "MotDePasse123".toCharArray());

        assertThrows(
                IllegalArgumentException.class,
                () -> serviceAuthentification.register(pseudo, "AutreMotDePasse".toCharArray())
        );
    }

    @Test
    void connexionEchoueSiMauvaisMotDePasse() {
        var pseudo = genererPseudoUnique();
        serviceAuthentification.register(pseudo, "MotDePasse123".toCharArray());

        var resultat = serviceAuthentification.login(pseudo, "MauvaisMotDePasse".toCharArray());

        assertTrue(resultat.isEmpty());
    }

    @Test
    void connexionEchoueSiUtilisateurInconnu() {
        var resultat = serviceAuthentification.login(genererPseudoUnique(), "MotDePasse123".toCharArray());

        assertTrue(resultat.isEmpty());
    }
}
