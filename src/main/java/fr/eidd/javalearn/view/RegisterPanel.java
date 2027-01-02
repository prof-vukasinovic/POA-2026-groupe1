package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.LoginController;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.service.JsonAuthService;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class RegisterPanel extends JPanel {

    private final LoginController controleur;
    private final JTextField champNom;
    private final JPasswordField champMotDePasse;
    private final JPasswordField champConfirmation;
    private final JLabel labelErreur;

    public RegisterPanel(NavigationController navigation) {
        this(new LoginController(new JsonAuthService(), navigation));
    }

    public RegisterPanel(LoginController controleur) {
        this.controleur = controleur;
        this.champNom = new JTextField(20);
        this.champMotDePasse = new JPasswordField(20);
        this.champConfirmation = new JPasswordField(20);
        this.labelErreur = new JLabel(" ");
        initialiserInterface();
    }

    private void initialiserInterface() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        var contraintes = new GridBagConstraints();
        contraintes.insets = new Insets(8, 8, 8, 8);
        contraintes.fill = GridBagConstraints.HORIZONTAL;

        var labelTitre = new JLabel("Inscription à JavaLearn", SwingConstants.CENTER);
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

        contraintes.gridy = 3;
        contraintes.gridx = 0;
        add(new JLabel("Confirmer le mot de passe :"), contraintes);

        contraintes.gridx = 1;
        add(champConfirmation, contraintes);

        labelErreur.setForeground(new Color(180, 35, 35));
        contraintes.gridy = 4;
        contraintes.gridx = 0;
        contraintes.gridwidth = 2;
        add(labelErreur, contraintes);

        var boutonValider = new JButton("S'inscrire");
        boutonValider.addActionListener(evenement -> traiterInscription());
        contraintes.gridy = 5;
        add(boutonValider, contraintes);

        var boutonRetour = new JButton("Déjà un compte ? Se connecter");
        boutonRetour.addActionListener(evenement -> {
            labelErreur.setText(" ");
            controleur.allerVersConnexion();
        });
        contraintes.gridy = 6;
        add(boutonRetour, contraintes);
    }

    private void traiterInscription() {
        var motDePasse = champMotDePasse.getPassword();
        var confirmation = champConfirmation.getPassword();
        try {
            if (!Arrays.equals(motDePasse, confirmation)) {
                labelErreur.setText("Les deux mots de passe ne correspondent pas.");
                return;
            }

            var messageErreur = controleur.inscrire(champNom.getText(), motDePasse);
            if (messageErreur.isPresent()) {
                labelErreur.setText(messageErreur.get());
            } else {
                labelErreur.setText(" ");
                champNom.setText("");
            }
        } finally {
            Arrays.fill(motDePasse, '\0');
            Arrays.fill(confirmation, '\0');
            champMotDePasse.setText("");
            champConfirmation.setText("");
        }
    }
}