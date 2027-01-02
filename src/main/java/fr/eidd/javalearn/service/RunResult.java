package fr.eidd.javalearn.service;

/** Resultat d'une execution de code. (P4) */
public record RunResult(boolean compiled, String stdout, String stderr, boolean timedOut) {
}
