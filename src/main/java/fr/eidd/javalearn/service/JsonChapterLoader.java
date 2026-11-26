package fr.eidd.javalearn.service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.model.Exercise;

/**
 * Lit les chapitres dans src/main/resources/chapters/ (P1).
 * On liste les fichiers en dur : lister un dossier a l'interieur d'un .jar
 * n'est pas fiable. Ajouter une ligne ici a chaque nouveau chapitre.
 */
public class JsonChapterLoader implements ChapterLoader {

    private static final Logger LOG = LogManager.getLogger(JsonChapterLoader.class);

    static final List<String> CHAPTER_FILES = List.of(
            "ch1-variables.json",   // P1
            "ch2-conditions.json",  // P2
            "ch3-boucles.json",     // P3
            "ch4-tableaux.json"     // P4
    );

    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Exercise.class, new ExerciseDeserializer())
            .create();

    @Override
    public List<Chapter> loadAll() {
        List<Chapter> chapters = new ArrayList<>();
        for (String file : CHAPTER_FILES) {
            String path = "/chapters/" + file;
            try (InputStream in = getClass().getResourceAsStream(path)) {
                if (in == null) {
                    LOG.warn("Chapitre absent : {}", path);
                    continue;
                }
                try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                    chapters.add(gson.fromJson(reader, Chapter.class));
                    LOG.debug("Chapitre charge : {}", path);
                }
            } catch (Exception e) {
                LOG.error("Impossible de lire {}", path, e);
            }
        }
        return chapters;
    }
}
