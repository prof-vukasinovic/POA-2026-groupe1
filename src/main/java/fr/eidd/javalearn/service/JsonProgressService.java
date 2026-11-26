package fr.eidd.javalearn.service;

import java.util.ArrayList;
import java.util.List;

/** Progression stockee dans ~/.javalearn/progress.json. (P3) */
public class JsonProgressService implements ProgressService {

    private final List<ProgressListener> listeners = new ArrayList<>();

    @Override
    public void record(String userId, String chapterId, String exerciseId, boolean correct) {
        // TODO P3 : enregistrer puis sauvegarder en JSON
        notifyListeners(userId);
    }

    @Override
    public double completion(String userId, String chapterId) {
        // TODO P3
        return 0.0;
    }

    @Override
    public List<String> toReview(String userId) {
        // TODO P3
        return List.of();
    }

    @Override
    public void addListener(ProgressListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String userId) {
        for (ProgressListener l : listeners) {
            l.progressChanged(userId);
        }
    }
}
