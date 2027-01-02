package fr.eidd.javalearn.service;

import java.util.List;

import fr.eidd.javalearn.model.Chapter;

/** Charge les chapitres du cours. (P1) */
public interface ChapterLoader {
    List<Chapter> loadAll();
}
