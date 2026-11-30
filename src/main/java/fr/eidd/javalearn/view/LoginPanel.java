package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.LoginController;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    private final LoginController controleur;
    private final JTextField champUtilisateur;
    private final JPasswordField champMotDePasse;
    private final JLabel labelErreur;

    public LoginPanel(LoginController controleur) {
        this.controleur = controleur;
        this.champUtilisateur = new JTextField(20);
        this.champMotDePasse = new JPasswordField(20);
        this.labelErreur = new JLabel(" ");

        initialiserInterface();
    }

    private void initialiserInterface() {
        setLayout(new GridBagLayout());

        JPanel panneauFormulaire = new JPanel(new GridBagLayout());
        panneauFormulaire.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridwidth = 2;

        JLabel labelTitre = new JLabel("JavaLearn", SwingConstants.CENTER);
        labelTitre.setFont(labelTitre.getFont().deriveFont(Font.BOLD, 26f));
        gbc.gridy = 0;
        panneauFormulaire.add(labelTitre, gbc);

        JLabel labelSousTitre = new JLabel("Connexion à votre espace", SwingConstants.CENTER);
        gbc.gridy = 1;
        panneauFormulaire.add(labelSousTitre, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        panneauFormulaire.add(new JLabel("Nom d'utilisateur"), gbc);

        gbc.gridx = 1;
        panneauFormulaire.add(champUtilisateur, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panneauFormulaire.add(new JLabel("Mot de passe"), gbc);

        gbc.gridx = 1;
        panneauFormulaire.add(champMotDePasse, gbc);

        labelErreur.setForeground(new Color(200, 40, 40));
        labelErreur.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panneauFormulaire.add(labelErreur, gbc);

        JButton boutonConnexion = new JButton("Se connecter");
        gbc.gridy = 5;
        panneauFormulaire.add(boutonConnexion, gbc);

        JButton boutonInscription = new JButton("Créer un compte");
        gbc.gridy = 6;
        panneauFormulaire.add(boutonInscription, gbc);

        boutonConnexion.addActionListener(e -> tenterConnexion());
        champMotDePasse.addActionListener(e -> tenterConnexion());
        boutonInscription.addActionListener(e -> {
            reinitialiserChamps();
            controleur.allerVersInscription();
        });

        add(panneauFormulaire);
    }

    private void tenterConnexion() {
        labelErreur.setText(" ");
        String nomUtilisateur = champUtilisateur.getText();
        char[] motDePasse = champMotDePasse.getPassword();

        try {
            controleur.login(nomUtilisateur, motDePasse);
            reinitialiserChamps();
        } catch (IllegalArgumentException ex) {
            labelErreur.setText(ex.getMessage());
            champMotDePasse.setText("");
        }
    }

    private void reinitialiserChamps() {
        champUtilisateur.setText("");
        champMotDePasse.setText("");
        labelErreur.setText(" ");
    }
}