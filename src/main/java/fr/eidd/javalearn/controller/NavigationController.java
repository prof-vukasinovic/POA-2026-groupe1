package fr.eidd.javalearn.controller;

import java.awt.CardLayout;

import javax.swing.JPanel;

import fr.eidd.javalearn.view.Screen;

/** Change d'ecran avec un CardLayout. (P2) */
public class NavigationController {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    /** Appele une fois par ecran au demarrage. */
    public void register(Screen screen, JPanel panel) {
        container.add(panel, screen.name());
    }

    public void show(Screen screen) {
        cardLayout.show(container, screen.name());
    }

    public JPanel getContainer() {
        return container;
    }
}
