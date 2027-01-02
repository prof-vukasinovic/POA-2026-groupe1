package fr.eidd.javalearn.service;

import java.time.Duration;

public class OutputCodeRunner implements CodeRunner {

    @Override
    public RunResult run(String source, Duration timeout) {
        return new RunResult(true, source == null ? "" : source, "", false);
    }
}