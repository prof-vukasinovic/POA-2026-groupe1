package fr.eidd.javalearn.model.exercise;

import java.util.List;

import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;
import fr.eidd.javalearn.service.AnswerNormalizer;

/** Texte a trous, un seul trou ; answers = variantes acceptees. (P2) */
public class FillBlankExercise extends Exercise {

    private String code;
    private List<String> answers;

     /** Constructeur vide : utilise par Gson pour lire le JSON. */
    public FillBlankExercise() {
    }

    /** Constructeur complet : pratique pour les tests. */
    public FillBlankExercise(String id, String code, List<String> answers, String explanation) {
        this.id = id;
        this.type = ExerciseType.FILL_BLANK;
        this.code = code;
        this.answers = answers;
        this.explanation = explanation;
    }

    /** La reponse de l'eleve est normalisee comme les reponses attendues. */
    @Override
    protected String normalize(String answer) {
        return AnswerNormalizer.normalize(answer);
    }

    @Override
    protected boolean isCorrect(String normalizedAnswer) {
        if (answers == null) {
                    return false;
        }       
        return answers.stream()
                        .map(AnswerNormalizer::normalize)
                        .anyMatch(normalizedAnswer::equals);  
    }

    public String getCode() { return code; }
    public List<String> getAnswers() { return answers; }
}
