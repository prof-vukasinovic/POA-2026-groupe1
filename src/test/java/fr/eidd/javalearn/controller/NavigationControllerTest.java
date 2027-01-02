package fr.eidd.javalearn.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import fr.eidd.javalearn.view.Screen;

class NavigationControllerTest {

    @Test
    void showAfficheLePanneauDemande() {
        NavigationController nav = new NavigationController();
        JPanel login = new JPanel();
        JPanel chapters = new JPanel();
        nav.register(Screen.LOGIN, login);
        nav.register(Screen.CHAPTERS, chapters);

        nav.show(Screen.CHAPTERS);

        assertTrue(chapters.isVisible());
        assertFalse(login.isVisible());
    }

    @Test
    void showSurEcranNonEnregistreNeChangeRien() {
        NavigationController nav = new NavigationController();
        JPanel login = new JPanel();
        nav.register(Screen.LOGIN, login);

        nav.show(Screen.DASHBOARD);   // jamais enregistre

        assertTrue(login.isVisible());
    }
}
