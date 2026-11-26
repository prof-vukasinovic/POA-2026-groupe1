package fr.eidd.javalearn.view;

import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import fr.eidd.javalearn.controller.NavigationController;

/** Ecran d'inscription. (P3) */
public class RegisterPanel extends JPanel {

    public RegisterPanel(NavigationController navigation) {
        super(new GridBagLayout());
        add(new JLabel("Inscription : a faire par P3"));
        // TODO P3
    }
}
