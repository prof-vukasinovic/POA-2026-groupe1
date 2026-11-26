package fr.eidd.javalearn.model;

/**
 * Exercice abstrait (P1). Pattern Template Method : check() fixe l'algorithme
 * de correction une seule fois, chaque sous-classe n'ecrit que isCorrect().
 * Les champs sont remplis par Gson depuis le JSON (voir ExerciseDeserializer).
 */
public abstract class Exercise {

    protected String id;
    protected ExerciseType type;
    protected String explanation;

    public final Feedback check(String answer) {
        if (answer == null || answer.isBlank()) {
            return new Feedback(false, "Reponse vide", explanation);
        }
        boolean ok = isCorrect(normalize(answer));
        return new Feedback(ok, ok ? "Bonne reponse" : "Pas tout a fait", explanation);
    }

    /** Nettoyage de la reponse avant comparaison. Redefinissable. */
    protected String normalize(String answer) {
        return answer.trim();
    }

    /** Chaque type d'exercice decide ce qu'est une bonne reponse. */
    protected abstract boolean isCorrect(String normalizedAnswer);

    public String getId() { return id; }
    public ExerciseType getType() { return type; }
    public String getExplanation() { return explanation; }
}
