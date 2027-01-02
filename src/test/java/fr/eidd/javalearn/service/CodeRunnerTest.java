package fr.eidd.javalearn.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class CodeRunnerTest {

    private final CodeRunner runner = new CompilingCodeRunner();

    private RunResult run(String body) {
        return runner.run("public class Main { public static void main(String[] a) throws Exception {"
                + body + "} }", Duration.ofSeconds(3));
    }

    @Test
    void afficheLaSortie() {
        RunResult r = run("for (int i = 0; i < 3; i++) System.out.print(i + \" \");");
        assertTrue(r.compiled());
        assertFalse(r.timedOut());
        assertEquals("0 1 2", r.stdout().trim());
    }

    @Test
    void conserveLesAccents() {
        assertEquals("\u00e9t\u00e9", run("System.out.print(\"\\u00e9t\\u00e9\");").stdout());
    }

    @Test
    void erreurDeCompilation() {
        RunResult r = run("int x = ;");
        assertFalse(r.compiled());
        assertTrue(r.stderr().contains("Main.java"));
    }

    @Test
    void exceptionALExecution() {
        RunResult r = run("throw new RuntimeException(\"boum\");");
        assertTrue(r.compiled());
        assertTrue(r.stderr().contains("boum"));
    }

    @Test
    void boucleInfinieInterrompue() {
        assertTrue(run("while (true) { }").timedOut());
    }

    @Test
    void systemExitNeFermePasLApplication() {
        assertEquals("ok", run("System.out.print(\"ok\"); System.exit(1);").stdout());
    }

    @Test
    void sortieTresLongueTronquee() {
        RunResult r = run("for (int i = 0; i < 100000; i++) System.out.println(i);");
        assertTrue(r.stdout().length() <= 100_000);
    }

    @Test
    void v1RenvoieLaSaisie() {
        assertEquals("1 2 3", new OutputCodeRunner().run("1 2 3", Duration.ofSeconds(3)).stdout());
    }
}