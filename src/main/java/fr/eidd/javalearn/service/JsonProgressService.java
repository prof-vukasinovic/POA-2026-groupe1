package fr.eidd.javalearn.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Progress;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class JsonProgressService implements ProgressService {

    private final Path fichierProgression;
    private final ChapterLoader chargeurChapitres;
    private final Gson gson;
    private final List<ProgressListener> observateurs;

    public JsonProgressService() {
        this(new JsonChapterLoader());
    }

    public JsonProgressService(ChapterLoader chargeurChapitres) {
        this(chargeurChapitres, Path.of(System.getProperty("user.home"), ".javalearn"));
    }

    public JsonProgressService(ChapterLoader chargeurChapitres, Path dossierDonnees) {
        this.chargeurChapitres = chargeurChapitres;
        this.fichierProgression = dossierDonnees.resolve("progress.json");
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.observateurs = new CopyOnWriteArrayList<>();
        initialiserDossier(dossierDonnees);
    }

    private void initialiserDossier(Path dossier) {
        try {
            Files.createDirectories(dossier);
        } catch (IOException erreur) {
            throw new IllegalStateException("Impossible de créer le dossier " + dossier, erreur);
        }
    }

    @Override
    public synchronized void record(String userId, String chapterId, String exerciseId, boolean correct) {
        if (userId == null || chapterId == null || exerciseId == null) {
            return;
        }

        var progressions = chargerTout();
        progressions.removeIf(progression ->
                userId.equals(progression.identifiantUtilisateur())
                        && chapterId.equals(progression.identifiantChapitre())
                        && exerciseId.equals(progression.identifiantExercice())
        );
        progressions.add(new Progress(userId, chapterId, exerciseId, correct));
        sauvegarderTout(progressions);

        notifierObservateurs(userId);
    }

    @Override
    public synchronized double completion(String userId, String chapterId) {
        if (userId == null || chapterId == null) {
            return 0.0;
        }

        var totalExercices = trouverNombreExercicesChapitre(chapterId);
        if (totalExercices <= 0) {
            return 0.0;
        }

        var reussis = chargerTout().stream()
                .filter(progression -> userId.equals(progression.identifiantUtilisateur()))
                .filter(progression -> chapterId.equals(progression.identifiantChapitre()))
                .filter(Progress::estReussi)
                .map(Progress::identifiantExercice)
                .distinct()
                .count();

        return Math.min(1.0, (double) reussis / totalExercices);
    }

    @Override
    public synchronized List<String> toReview(String userId) {
        if (userId == null) {
            return List.of();
        }

        return chargerTout().stream()
                .filter(progression -> userId.equals(progression.identifiantUtilisateur()))
                .filter(progression -> !progression.estReussi())
                .map(Progress::identifiantExercice)
                .distinct()
                .toList();
    }

    @Override
    public void addListener(ProgressListener listener) {
        if (listener != null) {
            observateurs.add(listener);
        }
    }

    private void notifierObservateurs(String userId) {
        for (var observateur : observateurs) {
            observateur.progressChanged(userId);
        }
    }

    private int trouverNombreExercicesChapitre(String chapterId) {
        if (chargeurChapitres == null) {
            return 0;
        }
        for (Chapter chapitre : chargeurChapitres.loadAll()) {
            if (chapterId.equals(chapitre.getId()) && chapitre.getExercises() != null) {
                return chapitre.getExercises().size();
            }
        }
        return 0;
    }

    private List<Progress> chargerTout() {
        if (!Files.exists(fichierProgression)) {
            return new ArrayList<>();
        }
        try (Reader lecteur = Files.newBufferedReader(fichierProgression, StandardCharsets.UTF_8)) {
            Type typeListe = new TypeToken<ArrayList<Progress>>() {}.getType();
            List<Progress> donnees = gson.fromJson(lecteur, typeListe);
            return donnees != null ? donnees : new ArrayList<>();
        } catch (IOException erreur) {
            throw new IllegalStateException("Erreur de lecture de progress.json", erreur);
        }
    }

    private void sauvegarderTout(List<Progress> donnees) {
        try (Writer redacteur = Files.newBufferedWriter(fichierProgression, StandardCharsets.UTF_8)) {
            gson.toJson(donnees, redacteur);
        } catch (IOException erreur) {
            throw new IllegalStateException("Erreur d'écriture dans progress.json", erreur);
        }
    }
}