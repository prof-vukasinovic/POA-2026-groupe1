package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.LoginController;

import javax.swing.*;
import java.awt.*;

public class RegisterPanel extends JPanel {

    private final LoginController controleur;
    private final JTextField champUtilisateur;
    private final JPasswordField champMotDePasse;
    private final JPasswordField champConfirmation;
    private final JLabel labelErreur;

    public RegisterPanel(LoginController controleur) {
        this.controleur = controleur;
        this.champUtilisateur = new JTextField(20);
        this.champMotDePasse = new JPasswordField(20);
        this.champConfirmation = new JPasswordField(20);
        this.labelErreur = new JLabel(" ", SwingConstants.CENTER);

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

        JLabel labelTitre = new JLabel("Créer un compte", SwingConstants.CENTER);
        labelTitre.setFont(labelTitre.getFont().deriveFont(Font.BOLD, 24f));
        gbc.gridy = 0;
        panneauFormulaire.add(labelTitre, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panneauFormulaire.add(new JLabel("Nom d'utilisateur"), gbc);

        gbc.gridx = 1;
        panneauFormulaire.add(champUtilisateur, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panneauFormulaire.add(new JLabel("Mot de passe"), gbc);

        gbc.gridx = 1;
        panneauFormulaire.add(champMotDePasse, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panneauFormulaire.add(new JLabel("Confirmer le mot de passe"), gbc);

        gbc.gridx = 1;
        panneauFormulaire.add(champConfirmation, gbc);

        labelErreur.setForeground(new Color(200, 40, 40));
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panneauFormulaire.add(labelErreur, gbc);

        JButton boutonInscription = new JButton("S'inscrire");
        gbc.gridy = 5;
        panneauFormulaire.add(boutonInscription, gbc);

        JButton boutonRetour = new JButton("← Retour à la connexion");
        gbc.gridy = 6;
        panneauFormulaire.add(boutonRetour, gbc);

        boutonInscription.addActionListener(e -> tenterInscription());
        champConfirmation.addActionListener(e -> tenterInscription());
        boutonRetour.addActionListener(e -> {
            reinitialiserChamps();
            controleur.allerVersConnexion();
        });

        add(panneauFormulaire);
    }

    private void tenterInscription() {
        labelErreur.setText(" ");
        try {
            controleur.register(
                    champUtilisateur.getText(),
                    champMotDePasse.getPassword(),
                    champConfirmation.getPassword()
            );
            reinitialiserChamps();
        } catch (IllegalArgumentException ex) {
            labelErreur.setText(ex.getMessage());
            champMotDePasse.setText("");
            champConfirmation.setText("");
        }
    }

    private void reinitialiserChamps() {
        champUtilisateur.setText("");
        champMotDePasse.setText("");
        champConfirmation.setText("");
        labelErreur.setText(" ");
    }
}