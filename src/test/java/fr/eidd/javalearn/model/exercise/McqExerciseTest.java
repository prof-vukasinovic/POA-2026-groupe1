package fr.eidd.javalearn.model.exercise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.gson.Gson;

import fr.eidd.javalearn.model.Feedback;

class McqExerciseTest {

    private McqExercise exercise;

    @BeforeEach
    void setUp() {
        String json = "{\"id\":\"t-1\",\"type\":\"MCQ\",\"question\":\"?\","
                + "\"choices\":[\"a\",\"b\",\"c\"],\"answer\":1,\"explanation\":\"car b\"}";
        exercise = new Gson().fromJson(json, McqExercise.class);
    }

    @Test
    void bonneReponse() {
        Feedback fb = exercise.check("1");
        assertTrue(fb.correct());
        assertEquals("car b", fb.explanation());
    }

    @Test
    void espacesIgnores() {
        assertTrue(exercise.check("  1 ").correct());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "2", "abc", "", "   "})
    void mauvaisesReponses(String answer) {
        assertFalse(exercise.check(answer).correct());
    }

    @Test
    void reponseNulle() {
        assertFalse(exercise.check(null).correct());
    }
}
