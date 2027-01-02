package fr.eidd.javalearn.controller;

import fr.eidd.javalearn.model.Chapter;
import fr.eidd.javalearn.service.ChapterLoader;
import fr.eidd.javalearn.service.ProgressService;
import fr.eidd.javalearn.service.Session;
import fr.eidd.javalearn.view.Screen;

import java.util.List;

public class DashboardController {

    private final ProgressService serviceProgression;
    private final ChapterLoader chargeurChapitres;
    private final NavigationController controleurNavigation;

    public DashboardController(
            ProgressService serviceProgression,
            ChapterLoader chargeurChapitres,
            NavigationController controleurNavigation
    ) {
        this.serviceProgression = serviceProgression;
        this.chargeurChapitres = chargeurChapitres;
        this.controleurNavigation = controleurNavigation;
    }

    public String getNomUtilisateur() {
        var utilisateur = Session.get().getCurrentUser();
        return utilisateur != null ? utilisateur.getNom() : "Invité";
    }

    public List<Chapter> getChapitres() {
        return chargeurChapitres != null ? chargeurChapitres.loadAll() : List.of();
    }

    public double getProgressionChapitre(String idChapitre) {
        var utilisateur = Session.get().getCurrentUser();
        if (utilisateur == null || serviceProgression == null) {
            return 0.0;
        }
        return serviceProgression.completion(utilisateur.getId(), idChapitre);
    }

    public List<String> getExercicesARevoir() {
        var utilisateur = Session.get().getCurrentUser();
        if (utilisateur == null || serviceProgression == null) {
            return List.of();
        }
        return serviceProgression.toReview(utilisateur.getId());
    }

    public void allerVersChapitres() {
        if (controleurNavigation != null) {
            controleurNavigation.show(Screen.CHAPTERS);
        }
    }

    public void deconnexion() {
        Session.get().setCurrentUser(null);
        if (controleurNavigation != null) {
            controleurNavigation.show(Screen.LOGIN);
        }
    }
}