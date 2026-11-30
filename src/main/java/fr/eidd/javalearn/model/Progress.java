package fr.eidd.javalearn.model;

public record Progress(String identifiantUtilisateur, String identifiantChapitre, String identifiantExercice, boolean estReussi) {
}