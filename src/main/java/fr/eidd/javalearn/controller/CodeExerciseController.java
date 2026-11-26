package fr.eidd.javalearn.controller;

import java.time.Duration;

import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.service.CodeRunner;
import fr.eidd.javalearn.service.RunResult;

/**
 * Exercices de code (P4) : lance CodeRunner puis passe la sortie a check().
 * A appeler depuis un SwingWorker, jamais sur l'EDT (l'interface gelerait).
 */
public class CodeExerciseController {

    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    private final CodeRunner codeRunner;

    public CodeExerciseController(CodeRunner codeRunner) {
        this.codeRunner = codeRunner;
    }

    public Feedback submit(Exercise exercise, String sourceCode) {
        RunResult result = codeRunner.run(sourceCode, TIMEOUT);
        if (result.timedOut()) {
            return new Feedback(false, "Temps depasse (boucle infinie ?)", exercise.getExplanation());
        }
        if (!result.compiled()) {
            return new Feedback(false, "Erreur : " + result.stderr(), exercise.getExplanation());
        }
        return exercise.check(result.stdout());
    }
}
