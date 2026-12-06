package fr.eidd.javalearn.model.exercise;

import java.util.List;

import fr.eidd.javalearn.model.Exercise;
import fr.eidd.javalearn.model.ExerciseType;

/**
 * QCM (P1). La reponse attendue est l'index du bon choix (0, 1, 2...).
 * La vue envoie l'index coche sous forme de texte, ex : "1".
 */
public class McqExercise extends Exercise {

    private String question;
    private List<String> choices;
    private int answer;

    /** Constructeur vide : utilise par Gson pour lire le JSON. */
    public McqExercise() {
    }

    /** Constructeur complet : pratique pour les tests. */
    public McqExercise(String id, String question, List<String> choices, int answer, String explanation) {
        this.id = id;
        this.type = ExerciseType.MCQ;
        this.question = question;
        this.choices = choices;
        this.answer = answer;
        this.explanation = explanation;
    }

    @Override
    protected boolean isCorrect(String normalizedAnswer) {
        try {
            int index = Integer.parseInt(normalizedAnswer);
            return index == answer;
        } catch (NumberFormatException e) {
            return false;   // l'utilisateur n'a pas envoye un nombre
        }
    }

    public String getQuestion() { return question; }
    public List<String> getChoices() { return choices; }
}