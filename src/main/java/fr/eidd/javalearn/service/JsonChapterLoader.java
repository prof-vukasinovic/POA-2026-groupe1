package fr.eidd.javalearn.service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;

/**
 * Lit les chapitres dans src/main/resources/chapters/ (P1).
 *
 * Un chapitre invalide (JSON mal forme, type inconnu, id manquant...) est ignore
 * avec un message ERROR dans les logs : l'application demarre quand meme
 * avec les autres chapitres.
 */
public class JsonChapterLoader implements ChapterLoader {

    private static final Logger LOG = LogManager.getLogger(JsonChapterLoader.class);

    /** Ajouter une ligne ici a chaque nouveau chapitre. */
    private static final String[] CHAPTER_FILES = {
            "ch1-variables.json",   // P1
            "ch2-conditions.json",  // P2
            "ch3-boucles.json",     // P3
            "ch4-tableaux.json"     // P4
    };

    private String folder;
    private String[] files;
    private Gson gson;

    /** Constructeur utilise par l'application. */
    public JsonChapterLoader() {
        this("/chapters/", CHAPTER_FILES);
    }

    /** Constructeur utilise par les tests, pour lire d'autres fichiers. */
    public JsonChapterLoader(String folder, String[] files) {
        this.folder = folder;
        this.files = files;
        GsonBuilder builder = new GsonBuilder();
        builder.registerTypeAdapter(Exercise.class, new ExerciseDeserializer());
        this.gson = builder.create();
    }

    @Override
    public List<Chapter> loadAll() {
        List<Chapter> chapters = new ArrayList<>();
        for (String file : files) {
            Chapter chapter = loadOne(folder + file);
            if (chapter != null) {
                chapters.add(chapter);
            }
        }
        LOG.info(chapters.size() + " chapitre(s) charge(s) sur " + files.length);
        return chapters;
    }

    /** Charge un fichier. Renvoie null si le chapitre est absent ou invalide. */
    private Chapter loadOne(String path) {
        InputStream in = getClass().getResourceAsStream(path);
        if (in == null) {
            LOG.warn("Chapitre absent : " + path);
            return null;
        }

        Chapter chapter;
        try {
            InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
            chapter = gson.fromJson(reader, Chapter.class);
            reader.close();
        } catch (JsonParseException e) {
            // JSON mal forme, type inconnu ou type manquant
            LOG.error("Chapitre ignore, " + path + " est invalide : " + e.getMessage());
            return null;
        } catch (Exception e) {
            LOG.error("Chapitre ignore, impossible de lire " + path, e);
            return null;
        }

        if (!isValid(chapter, path)) {
            return null;
        }
        LOG.debug("Chapitre charge : " + path);
        return chapter;
    }

    /** Verifie les champs obligatoires, que Gson ne verifie pas tout seul. */
    private boolean isValid(Chapter chapter, String path) {
        if (chapter == null) {
            LOG.error("Chapitre ignore, " + path + " est vide");
            return false;
        }
        if (chapter.getId() == null || chapter.getId().isBlank()) {
            LOG.error("Chapitre ignore, " + path + " : chapitre sans id");
            return false;
        }
        if (chapter.getExercises() == null) {
            LOG.error("Chapitre ignore, " + path + " : pas de liste exercises");
            return false;
        }
        for (int i = 0; i < chapter.getExercises().size(); i++) {
            Exercise exercise = chapter.getExercises().get(i);
            if (exercise == null || exercise.getId() == null || exercise.getId().isBlank()) {
                LOG.error("Chapitre ignore, " + path + " : l'exercice numero " + (i + 1) + " n'a pas d'id");
                return false;
            }
        }
        return true;
    }
}
