package fr.eidd.javalearn.view;

import fr.eidd.javalearn.controller.DashboardController;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.service.ProgressListener;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel implements ProgressListener {

    private final DashboardController controleur;
    private final JLabel labelTitre;
    private final JPanel panneauChapitres;
    private final JLabel labelARevoir;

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

        JPanel barreSuperieure = new JPanel(new BorderLayout());

        JButton boutonChapitres = new JButton("← Chapitres");
        boutonChapitres.addActionListener(e -> controleur.allerVersChapitres());

        JButton boutonDeconnexion = new JButton("Déconnexion");
        boutonDeconnexion.addActionListener(e -> controleur.deconnexion());

        labelTitre.setFont(labelTitre.getFont().deriveFont(Font.BOLD, 22f));

        barreSuperieure.add(boutonChapitres, BorderLayout.WEST);
        barreSuperieure.add(labelTitre, BorderLayout.CENTER);
        barreSuperieure.add(boutonDeconnexion, BorderLayout.EAST);
        add(barreSuperieure, BorderLayout.NORTH);

        panneauChapitres.setLayout(new BoxLayout(panneauChapitres, BoxLayout.Y_AXIS));
        JScrollPane defilementChapitres = new JScrollPane(panneauChapitres);
        defilementChapitres.setBorder(BorderFactory.createEmptyBorder());
        add(defilementChapitres, BorderLayout.CENTER);

        JPanel panneauInferieur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panneauInferieur.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        labelARevoir.setFont(labelARevoir.getFont().deriveFont(Font.BOLD, 14f));
        panneauInferieur.add(labelARevoir);
        add(panneauInferieur, BorderLayout.SOUTH);
    }

    public void rafraichir() {
        labelTitre.setText("Ma progression — " + controleur.getNomUtilisateur());
        panneauChapitres.removeAll();

        List<Chapter> chapitres = controleur.getChapitres();
        for (Chapter chapitre : chapitres) {
            double taux = controleur.getProgressionChapitre(chapitre.getId());
            int pourcentage = (int) Math.round(taux * 100);

            JPanel ligneChapitre = new JPanel(new BorderLayout(12, 6));
            ligneChapitre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
            ligneChapitre.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

            JLabel labelNomChapitre = new JLabel(chapitre.getTitle());
            labelNomChapitre.setPreferredSize(new Dimension(220, 28));

            JProgressBar barreProgression = new JProgressBar(0, 100);
            barreProgression.setValue(pourcentage);
            barreProgression.setStringPainted(true);
            barreProgression.setString(pourcentage + " %");

            ligneChapitre.add(labelNomChapitre, BorderLayout.WEST);
            ligneChapitre.add(barreProgression, BorderLayout.CENTER);
            panneauChapitres.add(ligneChapitre);
        }

        List<String> exercicesARevoir = controleur.getExercicesARevoir();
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