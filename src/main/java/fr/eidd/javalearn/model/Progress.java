package fr.eidd.javalearn.model;

import java.util.HashMap;
import java.util.Map;

/** Progression d'un utilisateur : id d'exercice -> reussi ou non. (P3) */
public class Progress {

    private String userId;
    private Map<String, Boolean> results = new HashMap<>();

    public Progress(String userId) {
        this.userId = userId;
    }

    public String getUserId() { return userId; }
    public Map<String, Boolean> getResults() { return results; }
}
