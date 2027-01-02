package fr.eidd.javalearn.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.eidd.javalearn.model.Feedback;

class McqExerciseTest {

    private McqExercise exercise;

    /** Execute avant CHAQUE test : on repart d'un QCM neuf. Bonne reponse = index 1 ("b"). */
    @BeforeEach
    void setUp() {
        exercise = new McqExercise("t-1", "Question ?", Arrays.asList("a", "b", "c"), 1, "car b");
    }

    @Test
    void bonneReponse() {
        Feedback feedback = exercise.check("1");
        assertTrue(feedback.correct());
        assertEquals("Bonne reponse", feedback.message());
        assertEquals("car b", feedback.explanation());
    }

    @Test
    void mauvaiseReponse() {
        Feedback feedback = exercise.check("0");
        assertFalse(feedback.correct());
        assertEquals("Pas tout a fait", feedback.message());
    }

    @Test
    void autreMauvaiseReponse() {
        assertFalse(exercise.check("2").correct());
    }

    @Test
    void reponseVide() {
        Feedback feedback = exercise.check("");
        assertFalse(feedback.correct());
        assertEquals("Reponse vide", feedback.message());
    }

    @Test
    void reponseAvecSeulementDesEspaces() {
        assertFalse(exercise.check("   ").correct());
    }

    @Test
    void reponseNulle() {
        assertFalse(exercise.check(null).correct());
    }

    @Test
    void reponseNonNumerique() {
        assertFalse(exercise.check("abc").correct());
    }

    @Test
    void espacesAutourDeLaReponseIgnores() {
        assertTrue(exercise.check("  1 ").correct());
    }
}