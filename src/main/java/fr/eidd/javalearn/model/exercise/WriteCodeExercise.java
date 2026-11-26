package fr.eidd.javalearn.model.exercise;

import fr.eidd.javalearn.model.Exercise;

/** Code a ecrire (P4). Meme principe que FixBugExercise : check() recoit la sortie. */
public class WriteCodeExercise extends Exercise {

    private String statement;
    private String starterCode;
    private String expectedOutput;

    @Override
    protected boolean isCorrect(String normalizedOutput) {
        // TODO P4
        return expectedOutput != null && expectedOutput.trim().equals(normalizedOutput);
    }

    public String getStatement() { return statement; }
    public String getStarterCode() { return starterCode; }
    public String getExpectedOutput() { return expectedOutput; }
}
