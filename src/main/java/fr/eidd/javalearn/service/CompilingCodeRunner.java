package fr.eidd.javalearn.service;

import java.time.Duration;

/**
 * V2 (P4) : vraie compilation avec javax.tools (necessite un JDK),
 * execution dans un processus separe (ProcessBuilder + java.home), timeout 3 s.
 */
public class CompilingCodeRunner implements CodeRunner {

    @Override
    public RunResult run(String source, Duration timeout) {
        // TODO P4 : V2
        return new RunResult(false, "", "CodeRunner V2 pas encore implemente", false);
    }
}
