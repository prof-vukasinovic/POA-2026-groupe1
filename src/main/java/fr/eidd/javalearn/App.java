package fr.eidd.javalearn;

import javax.swing.SwingUtilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.formdev.flatlaf.FlatLightLaf;

import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.ChapterLoader;
import fr.eidd.javalearn.service.CodeRunner;
import fr.eidd.javalearn.service.JsonAuthService;
import fr.eidd.javalearn.service.JsonChapterLoader;
import fr.eidd.javalearn.service.JsonProgressService;
import fr.eidd.javalearn.service.CompilingCodeRunner;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.view.MainFrame;

/**
 * Point d'entree (P1). Cree les services une seule fois et les donne a la vue.
 * C'est le seul endroit qui choisit les implementations concretes :
 * pour passer CodeRunner en V2, on change une seule ligne ici (pattern Strategy).
 */
public class App {

    private static final Logger LOG = LogManager.getLogger(App.class);

    public static void main(String[] args) {
        LOG.info("Demarrage de JavaLearn");
        FlatLightLaf.setup();

        ChapterLoader chapterLoader = new JsonChapterLoader();
        AuthService authService = new JsonAuthService();
        ProgressService progressService = new JsonProgressService();
        CodeRunner codeRunner = new CompilingCodeRunner();   // V2 : vraie compilation (V1 = OutputCodeRunner)

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(chapterLoader, authService, progressService, codeRunner);
            frame.setVisible(true);
            LOG.info("Fenetre principale affichee");
        });
    }
}
