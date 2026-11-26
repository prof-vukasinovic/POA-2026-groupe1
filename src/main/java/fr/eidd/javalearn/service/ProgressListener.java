package fr.eidd.javalearn.service;

/** Observateur de la progression, ex : DashboardPanel. (P3) */
public interface ProgressListener {
    void progressChanged(String userId);
}
