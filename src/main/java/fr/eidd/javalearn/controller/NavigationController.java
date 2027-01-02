package fr.eidd.javalearn.controller;
import java.awt.CardLayout;
import javax.swing.JPanel;
import fr.eidd.javalearn.view.Screen;
import java.util.EnumSet;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Change d'ecran avec un CardLayout. (P2) */
public class NavigationController {
    private static final Logger LOG = LogManager.getLogger(NavigationController.class);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);
    private final Set<Screen> registered = EnumSet.noneOf(Screen.class);


    /** Appele une fois par ecran au demarrage. */
    public void register(Screen screen, JPanel panel) {
        container.add(panel, screen.name());
        registered.add(screen);
        LOG.debug("Ecran enregistré : {}", screen);
    }

    public void show(Screen screen) {
        if (!registered.contains(screen)) {
            LOG.warn("Navigation impossible : ecran non enregistré {}", screen);
            return;
        }
        cardLayout.show(container, screen.name());
        LOG.info("Navigation vers {}", screen);    }

    public JPanel getContainer() {
        return container;
    }
}
