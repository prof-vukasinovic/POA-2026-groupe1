package fr.eidd.javalearn.model.exercise;

import java.util.List;

import fr.eidd.javalearn.model.Exercise;

/** Texte a trous, un seul trou ; answers = variantes acceptees. (P2) */
public class FillBlankExercise extends Exercise {

    private String code;
    private List<String> answers;

    @Override
    protected boolean isCorrect(String normalizedAnswer) {
        // TODO P2 : utiliser AnswerNormalizer (espaces, casse selon le cas)
        return answers != null && answers.contains(normalizedAnswer);
    }

    public String getCode() { return code; }
    public List<String> getAnswers() { return answers; }
}
