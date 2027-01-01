package fr.eidd.javalearn.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.Gson;

import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.Feedback;

class FillBlankExerciseTest {

    private FillBlankExercise exercise;

    /** Reponses acceptees : "<" et "<=". */
    @BeforeEach
    void setUp() {
        exercise = new FillBlankExercise("t-2", "for (int i = 0; i ___ 5; i++)",
                Arrays.asList("<", "<="), "i doit rester inferieur a 5");
    }

    @Test
    void bonneReponse() {
        Feedback feedback = exercise.check("<");
        assertTrue(feedback.correct());
        assertEquals("Bonne reponse", feedback.message());
        assertEquals("i doit rester inferieur a 5", feedback.explanation());
    }

    @Test
    void autreVarianteAcceptee() {
        assertTrue(exercise.check("<=").correct());
    }

    @Test
    void mauvaiseReponse() {
        assertFalse(exercise.check(">").correct());
    }

    @Test
    void espacesAutourIgnores() {
        assertTrue(exercise.check("  <  ").correct());
    }

    @Test
    void casseRespectee() {
        // Java est sensible a la casse : IF ne compile pas, string n'est pas String
        FillBlankExercise keyword = new FillBlankExercise("t-3", "___ (x > 0)",
                Arrays.asList("if"), "mot-cle de condition");
        assertTrue(keyword.check("if").correct());
        assertFalse(keyword.check("IF").correct());
    }

    @Test
    void espaceInterneNonIgnore() {
        assertFalse(exercise.check("< =").correct());
    }

    @Test
    void reponseVide() {
        Feedback feedback = exercise.check("");
        assertFalse(feedback.correct());
        assertEquals("Reponse vide", feedback.message());
    }

    @Test
    void reponseNulle() {
        assertFalse(exercise.check(null).correct());
    }

    @Test
    void lectureDepuisLeJson() {
        String json = "{\"id\":\"j-1\",\"type\":\"FILL_BLANK\",\"code\":\"x ___ 3\","
                + "\"answers\":[\"==\"],\"explanation\":\"egalite\"}";
        FillBlankExercise fromJson = new Gson().fromJson(json, FillBlankExercise.class);

        assertEquals(ExerciseType.FILL_BLANK, fromJson.getType());
        assertEquals("x ___ 3", fromJson.getCode());
        assertTrue(fromJson.check("==").correct());
    }
}