package fr.eidd.javalearn.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.model.exercise.FillBlankExercise;
import fr.eidd.javalearn.model.exercise.FixBugExercise;
import fr.eidd.javalearn.model.exercise.McqExercise;
import fr.eidd.javalearn.model.exercise.WriteCodeExercise;

class JsonChapterLoaderTest {

    @Test
    void chargeLeChapitre1AvecLesBonsTypes() {
        List<Chapter> chapters = new JsonChapterLoader().loadAll();
        assertFalse(chapters.isEmpty());

        Chapter ch1 = chapters.get(0);
        assertEquals("ch1", ch1.getId());
        assertNotNull(ch1.getLesson().content());

        // La factory doit avoir cree la bonne sous-classe pour chaque "type"
        assertInstanceOf(McqExercise.class, ch1.getExercises().get(0));
        assertInstanceOf(FillBlankExercise.class, ch1.getExercises().get(2));
        assertInstanceOf(FixBugExercise.class, ch1.getExercises().get(3));
        assertInstanceOf(WriteCodeExercise.class, ch1.getExercises().get(4));
        assertEquals(ExerciseType.MCQ, ch1.getExercises().get(0).getType());
    }

    @Test
    void chaqueExerciceAUnIdEtUneExplication() {
        for (Chapter c : new JsonChapterLoader().loadAll()) {
            c.getExercises().forEach(ex -> {
                assertNotNull(ex.getId());
                assertNotNull(ex.getExplanation(), "explanation manquante : " + ex.getId());
            });
        }
    }
}
