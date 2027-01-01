package fr.eidd.javalearn.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AnswerNormalizerTest {

    @ParameterizedTest
    @ValueSource(strings = {"<", "  <  ", "\t<\n"})
    void retireLesEspacesAuxExtremites(String input) {
        assertEquals("<", AnswerNormalizer.normalize(input));
    }

    @Test
    void garderLaCasse() {
        assertEquals("String", AnswerNormalizer.normalize("String"));
        assertEquals("IF", AnswerNormalizer.normalize("IF"));
    }

    @Test
    void reduitLesEspacesMultiplesAUnSeul() {
        assertEquals("new int", AnswerNormalizer.normalize("new    int"));
    }

    @Test
    void neSupprimePasLesEspacesInternes() {
        assertEquals("< =", AnswerNormalizer.normalize("< ="));
    }

    @Test
    void nullDonneChaineVide() {
        assertEquals("", AnswerNormalizer.normalize(null));
    }

    @Test
    void chaineVideResteVide() {
        assertEquals("", AnswerNormalizer.normalize(""));
        assertEquals("", AnswerNormalizer.normalize("   "));
    }
}