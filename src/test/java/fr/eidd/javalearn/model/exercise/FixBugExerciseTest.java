package fr.eidd.javalearn.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.google.gson.Gson;

class FixBugExerciseTest {

    private FixBugExercise exercice() {
        String json = "{\"id\":\"ch3-3\",\"type\":\"FIX_BUG\","
                + "\"code\":\"public class Main { }\","
                + "\"expectedOutput\":\"0 1 2\","
                + "\"hint\":\"Regarde la condition\","
                + "\"explanation\":\"...\"}";
        return new Gson().fromJson(json, FixBugExercise.class);
    }

    @Test
    void bonneSortieSurUneLigne() {
        assertTrue(exercice().check("0 1 2").correct());
    }

    @Test
    void bonneSortieSurPlusieursLignes() {
        assertTrue(exercice().check("0\n1\n2\n").correct());
    }

    @Test
    void mauvaiseSortie() {
        assertFalse(exercice().check("0 1").correct());
    }

    @Test
    void sortieVide() {
        assertFalse(exercice().check("").correct());
    }

    @Test
    void gsonRemplitLesChamps() {
        FixBugExercise e = exercice();
        assertEquals("Regarde la condition", e.getHint());
        assertTrue(e.getCode().contains("Main"));
    }
}