package fr.eidd.javalearn.service;

import java.util.List;

public interface ProgressService {
    void record(String identifiantUtilisateur, String identifiantChapitre, String identifiantExercice, boolean estCorrect);
    double completion(String identifiantUtilisateur, String identifiantChapitre);
    List<String> toReview(String identifiantUtilisateur);
    void addListener(ProgressListener ecouteur);
}