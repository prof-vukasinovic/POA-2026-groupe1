package fr.eidd.javalearn.view;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import fr.eidd.javalearn.controller.CodeExerciseController;
import fr.eidd.javalearn.controller.DashboardController;
import fr.eidd.javalearn.controller.ExerciseController;
import fr.eidd.javalearn.controller.LoginController;
import fr.eidd.javalearn.controller.NavigationController;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.service.AuthService;
import fr.eidd.javalearn.service.ChapterLoader;
import fr.eidd.javalearn.service.CodeRunner;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.view.exercise.McqPanel;
import fr.eidd.javalearn.view.exercise.CodeEditorPanel;
import fr.eidd.javalearn.view.exercise.FillBlankPanel;

/**
 * Fenetre principale (P2). SEUL P2 modifie ce fichier
 */
public class MainFrame extends JFrame {
//reçoit les 4 services de App = injection de dépendances
    public MainFrame(ChapterLoader chapterLoader, AuthService authService,
                     ProgressService progressService, CodeRunner codeRunner) {
        super("JavaLearn");

        NavigationController navigation = new NavigationController();
        LoginController loginController = new LoginController(authService, navigation);
        ExerciseController exerciseController = new ExerciseController(progressService);

        McqPanel mcqPanel = new McqPanel(exerciseController, navigation);
        FillBlankPanel fillBlankPanel = new FillBlankPanel(exerciseController, navigation);
        CodeEditorPanel codeEditorPanel = new CodeEditorPanel(
                new CodeExerciseController(codeRunner), exerciseController, navigation);
        LessonPanel lessonPanel = new LessonPanel(navigation, exerciseController);
        // Le tableau de bord lit le MEME service de progression que celui ou les
        // reponses sont enregistrees, et recoit la navigation (boutons Chapitres / Deconnexion)
        DashboardPanel dashboardPanel = new DashboardPanel(
                new DashboardController(progressService, chapterLoader, navigation), progressService);

        // Un panneau par type d'exercice, dans un conteneur avec son propre CardLayout
        CardLayout exerciseCards = new CardLayout();
        JPanel exerciseContainer = new JPanel(exerciseCards);
        exerciseContainer.add(mcqPanel, ExerciseType.MCQ.name());
        exerciseController.registerView(ExerciseType.MCQ, mcqPanel);
        exerciseContainer.add(fillBlankPanel, ExerciseType.FILL_BLANK.name());
        exerciseController.registerView(ExerciseType.FILL_BLANK, fillBlankPanel);
        // FIX_BUG et WRITE_CODE partagent le meme panneau (une seule carte "CODE")
        exerciseContainer.add(codeEditorPanel, "CODE");
        exerciseController.registerView(ExerciseType.FIX_BUG, codeEditorPanel);
        exerciseController.registerView(ExerciseType.WRITE_CODE, codeEditorPanel);

        exerciseController.setOnShowType(type -> {
            boolean code = type == ExerciseType.FIX_BUG || type == ExerciseType.WRITE_CODE;
            exerciseCards.show(exerciseContainer, code ? "CODE" : type.name());
            navigation.show(Screen.EXERCISE);
        });
        exerciseController.setOnFinished(() -> {
            JOptionPane.showMessageDialog(this,
                    "Chapitre terminé : " + exerciseController.getCorrectCount()
                            + "/" + exerciseController.getTotal() + " bonne(s) réponse(s)");
            navigation.show(Screen.CHAPTERS);
        });

        navigation.register(Screen.LOGIN, new LoginPanel(loginController, navigation));
        navigation.register(Screen.REGISTER, new RegisterPanel(loginController));
        navigation.register(Screen.CHAPTERS,
                new ChapterMenuPanel(chapterLoader.loadAll(), lessonPanel, navigation));
        navigation.register(Screen.LESSON, lessonPanel);
        navigation.register(Screen.EXERCISE, exerciseContainer);
        navigation.register(Screen.DASHBOARD, dashboardPanel);

        setContentPane(navigation.getContainer());
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        navigation.show(Screen.LOGIN);
    }
}
