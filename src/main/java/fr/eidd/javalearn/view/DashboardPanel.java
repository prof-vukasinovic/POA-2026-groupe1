package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.DashboardController;
import fr.eidd.javalearn.service.JsonChapterLoader;
import fr.eidd.javalearn.service.JsonProgressService;
import fr.eidd.javalearn.service.ProgressListener;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel implements ProgressListener {

    private final DashboardController controleur;
    private final JLabel labelTitre;
    private final JPanel panneauChapitres;
    private final JLabel labelARevoir;

    public DashboardPanel() {
        this(
                new DashboardController(
                        new JsonProgressService(),
                        new JsonChapterLoader(),
                        null
                ),
                null
        );
    }

    public DashboardPanel(DashboardController controleur, ProgressService serviceProgression) {
        this.controleur = controleur;
        this.labelTitre = new JLabel("Ma progression", SwingConstants.CENTER);
        this.panneauChapitres = new JPanel();
        this.labelARevoir = new JLabel("À revoir : aucun");

        if (serviceProgression != null) {
            serviceProgression.addListener(this);
        }

        initialiserInterface();
        rafraichir();
    }

    private void initialiserInterface() {
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        var barreSuperieure = new JPanel(new BorderLayout());

        var boutonChapitres = new JButton("← Chapitres");
        boutonChapitres.addActionListener(evenement -> controleur.allerVersChapitres());

        var boutonDeconnexion = new JButton("Déconnexion");
        boutonDeconnexion.addActionListener(evenement -> controleur.deconnexion());

        labelTitre.setFont(labelTitre.getFont().deriveFont(Font.BOLD, 22f));

        barreSuperieure.add(boutonChapitres, BorderLayout.WEST);
        barreSuperieure.add(labelTitre, BorderLayout.CENTER);
        barreSuperieure.add(boutonDeconnexion, BorderLayout.EAST);
        add(barreSuperieure, BorderLayout.NORTH);

        panneauChapitres.setLayout(new BoxLayout(panneauChapitres, BoxLayout.Y_AXIS));
        var defilementChapitres = new JScrollPane(panneauChapitres);
        defilementChapitres.setBorder(BorderFactory.createEmptyBorder());
        add(defilementChapitres, BorderLayout.CENTER);

        var panneauInferieur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panneauInferieur.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        labelARevoir.setFont(labelARevoir.getFont().deriveFont(Font.BOLD, 14f));
        panneauInferieur.add(labelARevoir);
        add(panneauInferieur, BorderLayout.SOUTH);
    }

    public void rafraichir() {
        labelTitre.setText("Ma progression — " + controleur.getNomUtilisateur());
        panneauChapitres.removeAll();

        for (var chapitre : controleur.getChapitres()) {
            var taux = controleur.getProgressionChapitre(chapitre.getId());
            var pourcentage = (int) Math.round(taux * 100);

            var ligneChapitre = new JPanel(new BorderLayout(12, 6));
            ligneChapitre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            ligneChapitre.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

            var labelNomChapitre = new JLabel(chapitre.getTitle());
            labelNomChapitre.setPreferredSize(new Dimension(220, 28));

            var barreProgression = new JProgressBar(0, 100);
            barreProgression.setValue(pourcentage);
            barreProgression.setStringPainted(true);
            barreProgression.setString(pourcentage + " %");

            ligneChapitre.add(labelNomChapitre, BorderLayout.WEST);
            ligneChapitre.add(barreProgression, BorderLayout.CENTER);
            panneauChapitres.add(ligneChapitre);
        }

        var exercicesARevoir = controleur.getExercicesARevoir();
        if (exercicesARevoir.isEmpty()) {
            labelARevoir.setText("À revoir : aucun");
        } else {
            labelARevoir.setText("À revoir : " + String.join(", ", exercicesARevoir));
        }

        panneauChapitres.revalidate();
        panneauChapitres.repaint();
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (visible) {
            rafraichir();
        }
    }

    @Override
    public void progressChanged(String userId) {
        if (Session.get().isLoggedIn() && Session.get().getCurrentUser().getId().equals(userId)) {
            SwingUtilities.invokeLater(this::rafraichir);
        }
    }
}