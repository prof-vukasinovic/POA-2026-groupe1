package fr.eidd.javalearn.service;

import java.time.Duration;

/** V1 (P4) : simulation simple, sans vraie compilation. */
public class OutputCodeRunner implements CodeRunner {

    @Override
    public RunResult run(String source, Duration timeout) {
        // TODO P4 : V1
        return new RunResult(false, "", "CodeRunner V1 pas encore implemente", false);
    }
}
