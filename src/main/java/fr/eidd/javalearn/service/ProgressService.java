package fr.eidd.javalearn.service;

import java.util.List;

/** Suivi de la progression (P3). Sujet du pattern Observer. */
public interface ProgressService {

    void record(String userId, String chapterId, String exerciseId, boolean correct);

    /** De 0.0 a 1.0 */
    double completion(String userId, String chapterId);

    /** Ids des exercices rates, a revoir. */
    List<String> toReview(String userId);

    void addListener(ProgressListener listener);
}
