package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.LoginController;
import fr.eidd.javalearn.controller.NavigationController;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class LoginPanel extends JPanel {

    private final LoginController controleur;
    private final JTextField champNom;
    private final JPasswordField champMotDePasse;
    private final JLabel labelErreur;

    public LoginPanel(LoginController controleur, NavigationController navigation) {
        this(controleur);
    }

    public LoginPanel(LoginController controleur) {
        this.controleur = controleur;
        this.champNom = new JTextField(20);
        this.champMotDePasse = new JPasswordField(20);
        this.labelErreur = new JLabel(" ");
        initialiserInterface();
    }

    private void initialiserInterface() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        var contraintes = new GridBagConstraints();
        contraintes.insets = new Insets(8, 8, 8, 8);
        contraintes.fill = GridBagConstraints.HORIZONTAL;

        var labelTitre = new JLabel("Connexion à JavaLearn", SwingConstants.CENTER);
        labelTitre.setFont(labelTitre.getFont().deriveFont(Font.BOLD, 22f));
        contraintes.gridx = 0;
        contraintes.gridy = 0;
        contraintes.gridwidth = 2;
        add(labelTitre, contraintes);

        contraintes.gridwidth = 1;
        contraintes.gridy = 1;
        contraintes.gridx = 0;
        add(new JLabel("Nom d'utilisateur :"), contraintes);

        contraintes.gridx = 1;
        add(champNom, contraintes);

        contraintes.gridy = 2;
        contraintes.gridx = 0;
        add(new JLabel("Mot de passe :"), contraintes);

        contraintes.gridx = 1;
        add(champMotDePasse, contraintes);

        labelErreur.setForeground(new Color(180, 35, 35));
        contraintes.gridy = 3;
        contraintes.gridx = 0;
        contraintes.gridwidth = 2;
        add(labelErreur, contraintes);

        var boutonConnexion = new JButton("Se connecter");
        boutonConnexion.addActionListener(evenement -> traiterConnexion());
        contraintes.gridy = 4;
        add(boutonConnexion, contraintes);

        var boutonInscription = new JButton("Créer un compte");
        boutonInscription.addActionListener(evenement -> {
            labelErreur.setText(" ");
            controleur.allerVersInscription();
        });
        contraintes.gridy = 5;
        add(boutonInscription, contraintes);
    }

    private void traiterConnexion() {
        var motDePasse = champMotDePasse.getPassword();
        try {
            var reussi = controleur.seConnecter(champNom.getText(), motDePasse);
            if (reussi) {
                labelErreur.setText(" ");
                champNom.setText("");
            } else {
                labelErreur.setText("Identifiants incorrects.");
            }
        } finally {
            Arrays.fill(motDePasse, '\0');
            champMotDePasse.setText("");
        }
    }
}