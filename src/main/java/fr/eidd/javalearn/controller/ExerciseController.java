package fr.eidd.javalearn.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.Feedback;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;

/** Corrige une reponse et enregistre la progression. (P1) */
public class ExerciseController {

    private static final Logger LOG = LogManager.getLogger(ExerciseController.class);

    private final ProgressService progressService;

    public ExerciseController(ProgressService progressService) {
        this.progressService = progressService;
    }

    public Feedback submit(Chapter chapter, Exercise exercise, String answer) {
        Feedback feedback = exercise.check(answer);
        LOG.info("Exercice {} : {}", exercise.getId(), feedback.correct() ? "reussi" : "rate");
        if (Session.get().isLoggedIn()) {
            progressService.record(Session.get().getCurrentUser().getId(),
                    chapter.getId(), exercise.getId(), feedback.correct());
        }
        return feedback;
    }
}
