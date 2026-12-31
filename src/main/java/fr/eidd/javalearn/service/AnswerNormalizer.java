package fr.eidd.javalearn.service;

import java.util.Locale;

//Normalise une reponse pour la comparer a une reponse attendue. (P2)
 
public final class AnswerNormalizer {

    private AnswerNormalizer() {
        // classe utilitaire : on ne l'instancie pas
    }

    /**
     * @param answer la reponse saisie (peut etre null)
     * @return la reponse en minuscules, sans espace en debut/fin,
     *         avec les espaces multiples reduits a un seul ; "" si answer est null
     */
    public static String normalize(String answer) {
        if (answer == null) {
            return "";
        }
        return answer.strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}
