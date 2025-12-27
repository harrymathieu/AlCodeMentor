package fr.umlv.m1.services;

import fr.umlv.m1.dto.ExecutionResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@ApplicationScoped
public class CodeRunnerService {

    public ExecutionResult compileAndTest(String solutionCode, String testCode) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("java-runner-");
            String solutionName = extractClassName(solutionCode);
            String testName = extractClassName(testCode);

            if (solutionName == null || testName == null) {
                return new ExecutionResult(false, "Nom de classe introuvable (public class X...)", false, List.of());
            }

            prepareFiles(tempDir, solutionName, solutionCode, testName, testCode);

            String compilationErrors = compile(tempDir);
            if (!compilationErrors.isEmpty()) {
                return new ExecutionResult(false, compilationErrors, false, List.of());
            }

            return runJUnitTests(tempDir, testName);
        } catch (Exception e) {
            e.printStackTrace(); // Gardé car présent dans ta version originale
            return new ExecutionResult(false, "Erreur interne: " + e.getMessage(), false, List.of());
        } finally {
            deleteDirectory(tempDir);
        }
    }

    // Extraction pour alléger la méthode principale
    private void prepareFiles(Path dir, String solName, String solCode, String testName, String testCode) throws IOException {
        writeJavaFile(dir, solName, removePackage(solCode));
        writeJavaFile(dir, testName, removePackage(testCode));
    }

    private String compile(Path tempDir) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

        File[] javaFiles = tempDir.toFile().listFiles((d, name) -> name.endsWith(".java"));
        if (javaFiles == null) return "Aucun fichier à compiler.";

        Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(javaFiles));
        // Ta logique de classpath originale
        List<String> options = Arrays.asList("-classpath", System.getProperty("java.class.path"), "-d", tempDir.toString());

        boolean success = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();
        fileManager.close();

        return success ? "" : formatCompilationErrors(diagnostics);
    }

    // Extraction pour alléger la méthode compile
    private String formatCompilationErrors(DiagnosticCollector<JavaFileObject> diagnostics) {
        return diagnostics.getDiagnostics().stream()
                .map(d -> {
                    String sourceName = (d.getSource() != null) ? d.getSource().getName() : "Unknown";
                    sourceName = sourceName.substring(sourceName.lastIndexOf(File.separator) + 1);
                    return String.format("[Erreur Compilation] Fichier: %s | Ligne: %d | Message: %s",
                            sourceName, d.getLineNumber(), d.getMessage(Locale.ENGLISH));
                })
                .collect(Collectors.joining("\n"));
    }

    private ExecutionResult runJUnitTests(Path tempDir, String testClassName) throws Exception {
        URL[] urls = { tempDir.toUri().toURL() };
        // Ta logique originale de ClassLoader
        try (URLClassLoader classLoader = new URLClassLoader(urls, Thread.currentThread().getContextClassLoader())) {
            Class<?> loadedTestClass = classLoader.loadClass(testClassName);

            // Exécution déléguée
            SummaryGeneratingListener listener = executeTestLauncher(loadedTestClass);

            var summary = listener.getSummary();
            boolean passed = summary.getTestsFailedCount() == 0 && summary.getTestsFoundCount() > 0;

            // Extraction des erreurs déléguée
            List<String> failures = extractFailures(summary, testClassName);

            return new ExecutionResult(true, "Compilation OK", passed, failures);
        }
    }

    // Extraction de la partie purement JUnit Platform
    private SummaryGeneratingListener executeTestLauncher(Class<?> testClass) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass))
                .build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        return listener;
    }

    // Extraction du parsing d'erreurs complexe
    private List<String> extractFailures(TestExecutionSummary summary, String testClassName) {
        return summary.getFailures().stream()
                .map(failure -> {
                    Throwable exception = failure.getException();
                    String testName = failure.getTestIdentifier().getDisplayName();
                    String message = exception.getMessage();
                    if (message == null || message.isBlank()) message = exception.getClass().getSimpleName();

                    StackTraceElement relevantTrace = Arrays.stream(exception.getStackTrace())
                            .filter(el -> el.getClassName().equals(testClassName) || !el.getClassName().startsWith("org.junit"))
                            .findFirst().orElse(null);

                    String location = (relevantTrace != null)
                            ? " (at line " + relevantTrace.getLineNumber() + " in " + relevantTrace.getMethodName() + ")" : "";
                    return String.format("[Echec Test] %s : %s%s", testName, message, location);
                })
                .collect(Collectors.toList());
    }

    private void deleteDirectory(Path path) {
        try {
            if (path != null && Files.exists(path)) {
                try (var walk = Files.walk(path)) {
                    walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
                }
            }
        } catch (IOException e) {
            System.err.println("Impossible de supprimer le dossier temporaire : " + e.getMessage());
        }
    }

    private void writeJavaFile(Path dir, String className, String code) throws IOException {
        StringBuilder newCode = new StringBuilder();
        if (!code.contains("import java.util.*;")) newCode.append("import java.util.*;\n");
        if (className.endsWith("Test") && (!code.contains("org.junit.jupiter.api.Test") || !code.contains("org.junit.jupiter.api.Assertions"))) {
            newCode.append("import org.junit.jupiter.api.*;\nimport static org.junit.jupiter.api.Assertions.*;\n");
        }
        newCode.append(code);
        Files.writeString(dir.resolve(className + ".java"), newCode.toString());
    }

    private String extractClassName(String code) {
        var matcher = java.util.regex.Pattern.compile("(class|interface|record)\\s+(\\w+)").matcher(code);
        return matcher.find() ? matcher.group(2) : null;
    }

    private String removePackage(String code) {
        return code.replaceAll("package\\s+.*;", "");
    }
}