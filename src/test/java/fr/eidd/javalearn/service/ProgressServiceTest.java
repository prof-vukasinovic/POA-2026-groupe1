package fr.eidd.javalearn.service;

import com.google.gson.Gson;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class ProgressServiceTest {

    @TempDir
    Path dossierTemporaire;

    private String ancienUserHome;
    private ProgressService serviceProgression;
    private String userIdTest;

    private static class ExerciceFactice extends Exercise {
        ExerciceFactice(String id) {
            this.id = id;
        }

        @Override
        protected boolean isCorrect(String normalizedAnswer) {
            return true;
        }
    }

    @BeforeEach
    void initialiser() {
        ancienUserHome = System.getProperty("user.home");
        System.setProperty("user.home", dossierTemporaire.toAbsolutePath().toString());

        userIdTest = "user-test-" + UUID.randomUUID();

        Chapter chapitre3 = new Gson().fromJson(
                "{\"id\":\"ch3\",\"title\":\"Les boucles\",\"exercises\":[]}",
                Chapter.class
        );
        chapitre3.getExercises().add(new ExerciceFactice("ch3-1"));
        chapitre3.getExercises().add(new ExerciceFactice("ch3-2"));

        ChapterLoader chargeurFictif = () -> List.of(chapitre3);
        serviceProgression = new JsonProgressService(chargeurFictif);
    }

    @AfterEach
    void restaurer() {
        System.setProperty("user.home", ancienUserHome);
    }

    @Test
    void enregistreEchecPuisReussiteEtMetAJourCompletion() {
        serviceProgression.record(userIdTest, "ch3", "ch3-1", false);

        assertEquals(0.0, serviceProgression.completion(userIdTest, "ch3"), 0.001);
        assertEquals(List.of("ch3-1"), serviceProgression.toReview(userIdTest));

        serviceProgression.record(userIdTest, "ch3", "ch3-1", true);

        assertEquals(0.5, serviceProgression.completion(userIdTest, "ch3"), 0.001);
        assertTrue(serviceProgression.toReview(userIdTest).isEmpty());
    }

    @Test
    void notifieObservateursLorsEnregistrement() {
        AtomicBoolean observateurNotifie = new AtomicBoolean(false);

        serviceProgression.addListener(userId -> {
            if (userIdTest.equals(userId)) {
                observateurNotifie.set(true);
            }
        });

        serviceProgression.record(userIdTest, "ch3", "ch3-2", true);

        assertTrue(observateurNotifie.get());
    }
}