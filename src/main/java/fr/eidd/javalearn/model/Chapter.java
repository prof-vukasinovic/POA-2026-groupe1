package fr.eidd.javalearn.model;

import java.util.ArrayList;
import java.util.List;

/** Un chapitre = une lecon + une liste d'exercices, lu depuis chapters/*.json. (P1) */
public class Chapter {

    private String id;
    private String title;
    private String lesson;
    private List<Exercise> exercises = new ArrayList<>();

    public String getId() { return id; }
    public String getTitle() { return title; }
    public List<Exercise> getExercises() { return exercises; }

    /** La lecon du chapitre sous forme d'objet (utilise par LessonPanel, P2). */
    public Lesson getLesson() {
        return new Lesson(title, lesson);
    }

    @Override
    public String toString() {
        return title;
    }
}
