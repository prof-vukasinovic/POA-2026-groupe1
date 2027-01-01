

package fr.eidd.javalearn.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * V2 : compile la classe Main puis l'execute dans un processus separe,
 * pour qu'une boucle infinie ou un System.exit ne touche pas l'application.
 */
public class CompilingCodeRunner implements CodeRunner {

    private static final int MAX_OUTPUT_BYTES = 100_000;

    @Override
    public RunResult run(String source, Duration timeout) {
    	
    	if (source == null || source.isBlank()) {
    	    return failure("Aucun code a executer");
    	}
    	
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return failure("Compilateur introuvable : lancez l'application avec un JDK, pas un JRE.");
        }

        Path dir = null;
        try {
            dir = Files.createTempDirectory("javalearn-");
            Path file = dir.resolve("Main.java");
            Files.writeString(file, source, StandardCharsets.UTF_8);

            ByteArrayOutputStream errors = new ByteArrayOutputStream();
            int status = compiler.run(null, null, errors,
                    "--release", "17", "-proc:none", "-encoding", "UTF-8",
                    "-d", dir.toString(), file.toString());
            if (status != 0) {
                return failure(errors.toString().replace(dir.toString() + java.io.File.separator, ""));
            }
            return execute(dir, timeout);
        } catch (IOException e) {
            return failure("Erreur d'execution : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return failure("Execution interrompue.");
        } finally {
            delete(dir);
        }
    }

    private RunResult execute(Path dir, Duration timeout) throws IOException, InterruptedException {
        // Sorties dans des fichiers 
        Path out = dir.resolve("stdout.txt");
        Path err = dir.resolve("stderr.txt");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        Process process = new ProcessBuilder(List.of(java, "-Xmx128m",
                "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
                "-cp", dir.toString(), "Main"))
                .directory(dir.toFile())
                .redirectOutput(out.toFile())
                .redirectError(err.toFile())
                .start();
        try {
            process.getOutputStream().close(); // un Scanner recoit la fin de flux au lieu d'attendre
            boolean finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
            if (!finished) {
                kill(process);
            }
            return new RunResult(true, read(out), read(err), !finished);
        } finally {
            if (process.isAlive()) {
                kill(process);
            }
        }
    }

    private static void kill(Process process) throws InterruptedException {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly().waitFor();
    }

    private static String read(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return new String(in.readNBytes(MAX_OUTPUT_BYTES), StandardCharsets.UTF_8);
        }
    }

    private static RunResult failure(String message) {
        return new RunResult(false, "", message, false);
    }

    private static void delete(Path dir) {
        if (dir == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException ignored) {
            // dossier temporaire : sans consequence
        }
    }
}