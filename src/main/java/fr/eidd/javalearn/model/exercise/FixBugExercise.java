package fr.eidd.javalearn.model.exercise;

import fr.eidd.javalearn.model.Exercise;

/**
 * Code a corriger (P4). Le controleur lance CodeRunner et passe la SORTIE
 * du programme a check() : le modele ne depend jamais d'un service.
 */
public class FixBugExercise extends Exercise {

    private String code;
    private String expectedOutput;
    private String hint;

    @Override
    protected boolean isCorrect(String normalizedOutput) {
        // TODO P4 : normaliser les sauts de ligne si besoin
        return expectedOutput != null && expectedOutput.trim().equals(normalizedOutput);
    }

    public String getCode() { return code; }
    public String getExpectedOutput() { return expectedOutput; }
    public String getHint() { return hint; }
}
