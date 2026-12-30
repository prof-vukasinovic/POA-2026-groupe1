package fr.eidd.javalearn.model.exercise;

import fr.eidd.javalearn.model.Exercise;


public class WriteCodeExercise extends Exercise {

    private String statement;
    private String starterCode;
    private String expectedOutput;
    
    @Override
    protected String normalize(String answer) {
    	return normalizeOutput(answer);
    	
    }

    @Override
    protected boolean isCorrect(String normalizedOutput) {
        return expectedOutput != null
        		&& normalizeOutput(expectedOutput).equals(normalizedOutput);  
    }
    
    private static String normalizeOutput(String text) {
        return text.replaceAll("\\s+", " ").trim();
    }
    
    public String getStatement() { return statement; }
    public String getStarterCode() { return starterCode; }
    public String getExpectedOutput() { return expectedOutput; }
}
