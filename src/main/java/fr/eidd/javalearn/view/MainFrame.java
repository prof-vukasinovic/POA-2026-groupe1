package fr.eidd.javalearn.view;

import javax.swing.JFrame;

import fr.eidd.javalearn.controller.ExerciseController;
import fr.eidd.javalearn.controller.LoginController;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.ChapterLoader;
import fr.eidd.javalearn.service.CodeRunner;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.view.exercise.McqPanel;

/**
 * Fenetre principale (P2). SEUL P2 modifie ce fichier : les autres livrent un JPanel
 * et P2 l'enregistre ici. Ca evite les conflits Git.
 */
public class MainFrame extends JFrame {

    public MainFrame(ChapterLoader chapterLoader, AuthService authService,
                     ProgressService progressService, CodeRunner codeRunner) {
        super("JavaLearn");

        NavigationController navigation = new NavigationController();
        LoginController loginController = new LoginController(authService, navigation);
        ExerciseController exerciseController = new ExerciseController(progressService);

        McqPanel mcqPanel = new McqPanel(exerciseController, navigation);
        LessonPanel lessonPanel = new LessonPanel(navigation);
        DashboardPanel dashboardPanel = new DashboardPanel();
        progressService.addListener(dashboardPanel);

        navigation.register(Screen.LOGIN, new LoginPanel(loginController, navigation));
        navigation.register(Screen.REGISTER, new RegisterPanel(navigation));
        navigation.register(Screen.CHAPTERS,
                new ChapterMenuPanel(chapterLoader.loadAll(), lessonPanel, mcqPanel, navigation));
        navigation.register(Screen.LESSON, lessonPanel);
        navigation.register(Screen.EXERCISE, mcqPanel);
        navigation.register(Screen.DASHBOARD, dashboardPanel);

        setContentPane(navigation.getContainer());
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        navigation.show(Screen.CHAPTERS);   // TODO P3 : demarrer sur LOGIN quand la connexion marche
    }
}
