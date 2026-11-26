package fr.eidd.javalearn.view;

import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import fr.eidd.javalearn.controller.LoginController;
import fr.eidd.javalearn.controller.NavigationController;

/** Ecran de connexion. (P3) */
public class LoginPanel extends JPanel {

    private final LoginController loginController;
    private final NavigationController navigation;

    public LoginPanel(LoginController loginController, NavigationController navigation) {
        super(new GridBagLayout());
        this.loginController = loginController;
        this.navigation = navigation;
        add(new JLabel("Connexion : a faire par P3"));
        // TODO P3 : JTextField nom, JPasswordField mot de passe, bouton Se connecter
    }
}
