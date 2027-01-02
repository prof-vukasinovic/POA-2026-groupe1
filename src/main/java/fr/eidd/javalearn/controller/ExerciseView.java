package fr.eidd.javalearn.controller;

import fr.eidd.javalearn.model.Exercise;

/**
 * Interface commune a tous les panneaux d'exercice (P1).
 * McqPanel, FillBlankPanel et CodeEditorPanel l'implementent :
 * ExerciseController leur donne un exercice, eux se contentent de l'afficher.
 */
public interface ExerciseView {

    /**
     * Affiche un exercice.
     * @param exercise l'exercice a afficher (a caster vers le bon type dans le panneau)
     * @param number   son numero dans le chapitre, a partir de 1
     * @param total    le nombre d'exercices affichables du chapitre
     */
    void showExercise(Exercise exercise, int number, int total);
}
