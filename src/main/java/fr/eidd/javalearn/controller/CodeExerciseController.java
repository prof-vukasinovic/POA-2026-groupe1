package fr.eidd.javalearn.controller;

import java.time.Duration;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.service.CodeRunner;
import fr.eidd.javalearn.service.RunResult;

/** Execute le code de l'eleve puis fait corriger sa sortie. (P4) */
public class CodeExerciseController {

    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private final CodeRunner runner;
    private final ExerciseController exerciseController;

    public CodeExerciseController(CodeRunner runner, ExerciseController exerciseController) {
        this.runner = runner;
        this.exerciseController = exerciseController;
    }

    /** ppeler hors de l'EDT (SwingWorker). */
    public Feedback submit(Chapter chapter, Exercise exercise, String source) {
        RunResult result = runner.run(source, TIMEOUT);
        if (!result.compiled()) {
            return error("Erreur de compilation :\n" + result.stderr());
        }
        if (result.timedOut()) {
            return error("Temps dépassé : boucle infinie ?");
        }
        if (!result.stderr().isEmpty()) {
            return error("Erreur à l'exécution :\n" + result.stderr());
        }
        return exerciseController.submit(chapter, exercise, result.stdout());
    }

    private static Feedback error(String message) {
        return new Feedback(false, message, "");
    }
}