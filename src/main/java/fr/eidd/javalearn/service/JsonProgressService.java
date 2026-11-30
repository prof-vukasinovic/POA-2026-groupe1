package fr.eidd.javalearn.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import fr.eidd.javalearn.model.Chapter;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class JsonProgressService implements ProgressService {

    // Règle P3 : Stockage dans le dossier système de l'utilisateur
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".javalearn";
    private static final String FILE_PATH = DATA_DIR + File.separator + "progress.json";

    private final Gson gson;
    private final ChapterLoader chapterLoader;
    private final List<ProgressListener> listeners;

    // Structure interne dédiée à Gson pour structurer le fichier progress.json
    private static class UserProgress {
        String userId;
        Map<String, Set<String>> correctExercisesByChapter = new HashMap<>();
        Set<String> exercisesToReview = new HashSet<>();

        public UserProgress(String userId) {
            this.userId = userId;
        }
    }

    // Le constructeur demande le ChapterLoader (développé par Ismail/P1) pour
    // pouvoir compter le nombre total d'exercices d'un chapitre et calculer le pourcentage.
    public JsonProgressService(ChapterLoader chapterLoader) {
        this.chapterLoader = chapterLoader;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.listeners = new CopyOnWriteArrayList<>();
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        try {
            Path path = Paths.get(DATA_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le dossier de données : " + DATA_DIR, e);
        }
    }

    private Map<String, UserProgress> loadAllProgress() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return new HashMap<>();

        try (Reader reader = new FileReader(file)) {
            Type type = new TypeToken>(){}.getType();
            Map<String, UserProgress> data = gson.fromJson(reader, type);
            return data == null ? new HashMap<>() : data;
        } catch (IOException e) {
            System.err.println("Erreur de lecture de la progression : " + e.getMessage());
            return new HashMap<>();
        }
    }

    private void saveAllProgress(Map<String, UserProgress> data) {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de sauvegarde de la progression", e);
        }
    }

    @Override
    public void record(String userId, String chapterId, String exerciseId, boolean correct) {
        Map<String, UserProgress> allProgress = loadAllProgress();
        UserProgress userProgress = allProgress.computeIfAbsent(userId, UserProgress::new);

        Set<String> correctInChapter = userProgress.correctExercisesByChapter
                .computeIfAbsent(chapterId, k -> new HashSet<>());

        if (correct) {
            correctInChapter.add(exerciseId);
            // Si l'exercice est réussi, on le retire de la liste "À revoir"
            userProgress.exercisesToReview.remove(exerciseId);
        } else {
            // Si c'est un échec, on l'ajoute à la liste "À revoir"
            userProgress.exercisesToReview.add(exerciseId);
        }

        saveAllProgress(allProgress);
        notifyListeners(userId);
    }

    @Override
    public double completion(String userId, String chapterId) {
        Map<String, UserProgress> allProgress = loadAllProgress();
        UserProgress userProgress = allProgress.get(userId);

        if (userProgress == null || !userProgress.correctExercisesByChapter.containsKey(chapterId)) {
            return 0.0;
        }

        int correctCount = userProgress.correctExercisesByChapter.get(chapterId).size();

        // Récupère le nombre total d'exercices du chapitre grâce au ChapterLoader
        int totalExercises = 1;
        if (chapterLoader != null) {
            for (Chapter chapter : chapterLoader.loadAll()) {
                if (chapter.getId().equals(chapterId)) {
                    totalExercises = chapter.getExercises().size();
                    break;
                }
            }
        }

        return Math.min(1.0, (double) correctCount / totalExercises);
    }

    @Override
    public List<String> toReview(String userId) {
        Map<String, UserProgress> allProgress = loadAllProgress();
        UserProgress userProgress = allProgress.get(userId);

        if (userProgress == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(userProgress.exercisesToReview);
    }

    @Override
    public void addListener(ProgressListener listener) {
        listeners.add(listener);
    }

    private void notifyListeners(String userId) {
        for (ProgressListener listener : listeners) {
            listener.progressChanged(userId); // Déclenche le rafraîchissement du Dashboard
        }
    }
}