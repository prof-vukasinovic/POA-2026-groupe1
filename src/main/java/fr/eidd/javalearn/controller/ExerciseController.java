package fr.eidd.javalearn.controller;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;

/**
 * Deroule les exercices d'un chapitre et les corrige (P1).
 *
 * C'est "l'aiguilleur" : pour chaque exercice, il regarde son type
 * et le donne au panneau enregistre pour ce type. Les panneaux ne
 * connaissent ni le chapitre ni l'ordre des exercices.
 *
 * Branchement (fait par P2 dans MainFrame) :
 *   controller.registerView(ExerciseType.MCQ, mcqPanel);
 *   controller.setOnShowType(type -> ... afficher la bonne carte ...);
 *   controller.setOnFinished(() -> navigation.show(Screen.CHAPTERS));
 */
public class ExerciseController {

    private static final Logger LOG = LogManager.getLogger(ExerciseController.class);

    private final ProgressService progressService;

    /** Un panneau par type d'exercice. FIX_BUG et WRITE_CODE peuvent pointer sur le meme. */
    private final Map<ExerciseType, ExerciseView> views = new EnumMap<>(ExerciseType.class);

    /** Previent la fenetre quel type de panneau montrer (pour le CardLayout). */
    private Consumer<ExerciseType> onShowType = type -> { };
    /** Previent la fenetre que le chapitre est fini. */
    private Runnable onFinished = () -> { };

    private Chapter chapter;
    private List<Exercise> exercises = List.of();
    private int index;
    private int correctCount;

    public ExerciseController(ProgressService progressService) {
        this.progressService = progressService;
    }

    // ---------- Branchement ----------

    public void registerView(ExerciseType type, ExerciseView view) {
        views.put(type, view);
    }

    public void setOnShowType(Consumer<ExerciseType> onShowType) {
        this.onShowType = onShowType;
    }

    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }

    // ---------- Deroulement d'un chapitre ----------

    /**
     * Demarre les exercices d'un chapitre. Les exercices dont le type n'a pas
     * encore de panneau sont ignores, mais avec un WARN dans les logs
     * (plus de disparition silencieuse).
     */
    public void startChapter(Chapter chapter) {
        this.chapter = chapter;
        this.exercises = chapter.getExercises().stream()
                .filter(this::hasView)
                .toList();
        this.index = 0;
        this.correctCount = 0;
        LOG.info("Chapitre {} : {} exercice(s) affichable(s) sur {}",
                chapter.getId(), exercises.size(), chapter.getExercises().size());
        showCurrent();
    }

    /** Corrige la reponse a l'exercice affiche (QCM, texte a trous). */
    public Feedback submit(String answer) {
        Exercise exercise = getCurrentExercise();
        if (exercise == null) {
            throw new IllegalStateException("Aucun exercice en cours");
        }
        Feedback feedback = exercise.check(answer);
        record(feedback);
        return feedback;
    }

    /**
     * Enregistre un resultat deja calcule ailleurs.
     * Pour les exercices de code : CodeExerciseController corrige (dans un SwingWorker),
     * puis le panneau appelle record(feedback).
     */
    public void record(Feedback feedback) {
        Exercise exercise = getCurrentExercise();
        if (exercise == null) {
            throw new IllegalStateException("Aucun exercice en cours");
        }
        if (feedback.correct()) {
            correctCount++;
        }
        LOG.info("Exercice {} : {}", exercise.getId(), feedback.correct() ? "reussi" : "rate");
        if (Session.get().isLoggedIn()) {
            progressService.record(Session.get().getCurrentUser().getId(),
                    chapter.getId(), exercise.getId(), feedback.correct());
        }
    }

    /** Passe a l'exercice suivant, ou termine le chapitre. */
    public void next() {
        index++;
        showCurrent();
    }

    // ---------- Lecture de l'etat ----------

    /** L'exercice affiche, ou null si le chapitre est fini. */
    public Exercise getCurrentExercise() {
        return isFinished() ? null : exercises.get(index);
    }

    public boolean isFinished() {
        return index >= exercises.size();
    }

    public int getCorrectCount() { return correctCount; }

    public int getTotal() { return exercises.size(); }

    // ---------- Interne ----------

    private boolean hasView(Exercise exercise) {
        if (views.containsKey(exercise.getType())) {
            return true;
        }
        LOG.warn("Exercice {} ignore : aucun panneau pour le type {}",
                exercise.getId(), exercise.getType());
        return false;
    }

    private void showCurrent() {
        if (isFinished()) {
            LOG.info("Chapitre {} termine : {}/{}", chapter.getId(), correctCount, exercises.size());
            onFinished.run();
            return;
        }
        Exercise exercise = exercises.get(index);
        onShowType.accept(exercise.getType());
        views.get(exercise.getType()).showExercise(exercise, index + 1, exercises.size());
    }
}
