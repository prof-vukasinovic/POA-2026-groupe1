package fr.eidd.javalearn.model.exercise;

import java.util.List;

import fr.eidd.javalearn.model.Exercise;

/**
 * QCM (P1). La reponse attendue est l'index du bon choix (0, 1, 2...).
 * La vue envoie l'index coche sous forme de texte, ex : "1".
 */
public class McqExercise extends Exercise {

    private String question;
    private List<String> choices;
    private int answer;

    @Override
    protected boolean isCorrect(String normalizedAnswer) {
        try {
            return Integer.parseInt(normalizedAnswer) == answer;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String getQuestion() { return question; }
    public List<String> getChoices() { return choices; }
}
