package fr.eidd.javalearn.view;

import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;

import fr.eidd.javalearn.service.ProgressListener;

/** Tableau de bord, mis a jour automatiquement (pattern Observer). (P3) */
public class DashboardPanel extends JPanel implements ProgressListener {

    public DashboardPanel() {
        super(new GridBagLayout());
        add(new JLabel("Tableau de bord : a faire par P3"));
    }

    @Override
    public void progressChanged(String userId) {
        // TODO P3 : rafraichir les barres de progression
    }
}
