package fr.eidd.javalearn.model.exercise;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.google.gson.Gson;

class WriteCodeExerciseTest {

    private WriteCodeExercise exercice() {
        String json = "{\"id\":\"ch4-4\",\"type\":\"WRITE_CODE\","
                + "\"statement\":\"Affiche 1 2 3\","
                + "\"starterCode\":\"public class Main { }\","
                + "\"expectedOutput\":\"1 2 3\","
                + "\"explanation\":\"...\"}";
        return new Gson().fromJson(json, WriteCodeExercise.class);
    }

    @Test
    void bonneSortieSurUneLigne() {
        assertTrue(exercice().check("1 2 3").correct());
    }

    @Test
    void bonneSortieSurPlusieursLignes() {
        assertTrue(exercice().check("1\n2\n3\n").correct());
    }

    @Test
    void mauvaiseSortie() {
        assertFalse(exercice().check("1 2").correct());
    }

    @Test
    void sortieVide() {
        assertFalse(exercice().check("").correct());
    }

    @Test
    void gsonRemplitLesChamps() {
        WriteCodeExercise e = exercice();
        assertTrue(e.getStatement().startsWith("Affiche"));
        assertTrue(e.getStarterCode().contains("Main"));
    }
}