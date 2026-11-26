package fr.eidd.javalearn.service;

import java.time.Duration;

/** Execute le code de l'utilisateur. Pattern Strategy : V1 et V2 interchangeables. (P4) */
public interface CodeRunner {
    RunResult run(String source, Duration timeout);
}
