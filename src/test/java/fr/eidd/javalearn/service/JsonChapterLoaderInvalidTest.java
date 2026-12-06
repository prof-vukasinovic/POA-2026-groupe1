package fr.eidd.javalearn.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.eidd.javalearn.model.Chapter;

/**
 * Un chapitre invalide doit etre ignore, sans faire planter l'application.
 * Les fichiers de test sont dans src/test/resources/chapters-test/
 */
class JsonChapterLoaderInvalidTest {

    /** Charge un seul fichier du dossier de test. */
    private List<Chapter> load(String file) {
        String[] files = { file };
        JsonChapterLoader loader = new JsonChapterLoader("/chapters-test/", files);
        return loader.loadAll();
    }

    @Test
    void chapitreValideEstCharge() {
        List<Chapter> chapters = load("valide.json");
        assertEquals(1, chapters.size());
        assertEquals("t1", chapters.get(0).getId());
    }

    @Test
    void jsonMalFormeEstIgnore() {
        assertTrue(load("mal-forme.json").isEmpty());
    }

    @Test
    void typeInconnuEstIgnore() {
        assertTrue(load("type-inconnu.json").isEmpty());
    }

    @Test
    void exerciceSansTypeEstIgnore() {
        assertTrue(load("sans-type.json").isEmpty());
    }

    @Test
    void exerciceSansIdEstIgnore() {
        assertTrue(load("exercice-sans-id.json").isEmpty());
    }

    @Test
    void chapitreSansIdEstIgnore() {
        assertTrue(load("chapitre-sans-id.json").isEmpty());
    }

    @Test
    void fichierVideEstIgnore() {
        assertTrue(load("vide.json").isEmpty());
    }

    @Test
    void fichierAbsentEstIgnore() {
        assertTrue(load("fichier-absent.json").isEmpty());
    }

    @Test
    void unChapitreInvalideNeBloquePasLesAutres() {
        String[] files = { "mal-forme.json", "valide.json", "type-inconnu.json" };
        JsonChapterLoader loader = new JsonChapterLoader("/chapters-test/", files);
        List<Chapter> chapters = loader.loadAll();
        assertEquals(1, chapters.size());
        assertEquals("t1", chapters.get(0).getId());
    }
}
