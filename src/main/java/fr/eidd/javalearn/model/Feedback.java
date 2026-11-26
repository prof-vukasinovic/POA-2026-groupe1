package fr.eidd.javalearn.model;

/** Resultat d'une correction, identique pour tous les types d'exercice. (P1) */
public record Feedback(boolean correct, String message, String explanation) {
}
