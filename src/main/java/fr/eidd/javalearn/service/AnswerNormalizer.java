package fr.eidd.javalearn.service;

/** Nettoyage des reponses tapees (P2). */
public final class AnswerNormalizer {

    private AnswerNormalizer() { }

    /** Supprime les espaces en trop : "  i  <  5 " devient "i < 5". */
    public static String normalize(String answer) {
        if (answer == null) {
            return "";
        }
        // TODO P2 : decider des regles (casse, espaces autour des operateurs...)
        return answer.trim().replaceAll("\\s+", " ");
    }
}
