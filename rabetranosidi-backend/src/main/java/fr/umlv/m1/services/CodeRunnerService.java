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
                return new ExecutionResult(false, "Classe introuvable", false, List.of());
            }

            prepareFiles(tempDir, solutionName, solutionCode, testName, testCode);

            String compilationErrors = compile(tempDir);
            if (!compilationErrors.isEmpty()) {
                return new ExecutionResult(false, compilationErrors, false, List.of());
            }

            return runJUnitTests(tempDir, testName);
        } catch (Exception e) {
            e.printStackTrace();
            return new ExecutionResult(false, "Erreur interne: " + e.getMessage(), false, List.of());
        } finally {
            deleteDirectory(tempDir);
        }
    }

    private void prepareFiles(Path dir, String solName, String solCode, String testName, String testCode) throws IOException {
        writeJavaFile(dir, solName, removePackage(solCode));
        writeJavaFile(dir, testName, removePackage(testCode));
    }

    private String compile(Path tempDir) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

        File[] javaFiles = tempDir.toFile().listFiles((d, name) -> name.endsWith(".java"));
        if (javaFiles == null) return "Aucun fichier.";

        Iterable<? extends JavaFileObject> units = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(javaFiles));

        // --- CORRECTION ROBUSTE ---
        String cp = buildClasspath();
        List<String> options = Arrays.asList("-classpath", cp, "-d", tempDir.toString());

        boolean success = compiler.getTask(null, fileManager, diagnostics, options, null, units).call();
        fileManager.close();

        return success ? "" : formatCompilationErrors(diagnostics);
    }

    // Cette méthode cherche les JARs partout où ils pourraient se cacher
    private String buildClasspath() {
        Set<String> cp = new HashSet<>();
        // 1. Base (pour Dev Mode)
        cp.add(System.getProperty("java.class.path"));

        // 2. Recherche du dossier 'lib/main' (pour Prod / Fast-Jar)
        // On teste plusieurs chemins possibles selon d'où tu lances la commande
        List<String> potentialPaths = List.of(
                "lib/main",                     // Si tu es DANS target/quarkus-app
                "target/quarkus-app/lib/main",  // Si tu es à la RACINE du projet
                "../lib/main"                   // Cas rare
        );

        boolean libsFound = false;
        for (String path : potentialPaths) {
            File libDir = new File(path);
            if (libDir.exists() && libDir.isDirectory()) {
                File[] jars = libDir.listFiles((dir, name) -> name.endsWith(".jar"));
                if (jars != null && jars.length > 0) {
                    for (File jar : jars) cp.add(jar.getAbsolutePath());
                    libsFound = true;
                    // System.out.println("✅ Bibliothèques trouvées dans : " + libDir.getAbsolutePath());
                    break; // On a trouvé, on arrête de chercher
                }
            }
        }

        if (!libsFound) {
            System.err.println("⚠️ ATTENTION : Impossible de trouver le dossier lib/main pour JUnit ! La compilation risque d'échouer.");
        }

        return String.join(File.pathSeparator, cp);
    }

    private String formatCompilationErrors(DiagnosticCollector<JavaFileObject> diagnostics) {
        return diagnostics.getDiagnostics().stream()
                .map(d -> {
                    String srcName = (d.getSource() != null) ? d.getSource().getName() : "Unknown";
                    srcName = srcName.substring(srcName.lastIndexOf(File.separator) + 1);
                    return String.format("[Erreur] %s | Ligne %d: %s", srcName, d.getLineNumber(), d.getMessage(Locale.ENGLISH));
                })
                .collect(Collectors.joining("\n"));
    }

    private ExecutionResult runJUnitTests(Path tempDir, String testClassName) throws Exception {
        URL[] urls = { tempDir.toUri().toURL() };
        try (URLClassLoader classLoader = new URLClassLoader(urls, Thread.currentThread().getContextClassLoader())) {
            Class<?> loadedTestClass = classLoader.loadClass(testClassName);
            SummaryGeneratingListener listener = executeTests(loadedTestClass);
            var summary = listener.getSummary();
            boolean passed = summary.getTestsFailedCount() == 0 && summary.getTestsFoundCount() > 0;
            return new ExecutionResult(true, "Compilation OK", passed, extractFailures(summary, testClassName));
        }
    }

    private SummaryGeneratingListener executeTests(Class<?> testClass) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(testClass)).build();
        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);
        return listener;
    }

    private List<String> extractFailures(TestExecutionSummary summary, String testClassName) {
        return summary.getFailures().stream()
                .map(failure -> {
                    Throwable ex = failure.getException();
                    String msg = (ex.getMessage() != null && !ex.getMessage().isBlank()) ? ex.getMessage() : ex.getClass().getSimpleName();
                    StackTraceElement trace = Arrays.stream(ex.getStackTrace())
                            .filter(el -> el.getClassName().equals(testClassName)).findFirst().orElse(null);
                    String loc = (trace != null) ? " (Ligne " + trace.getLineNumber() + ")" : "";
                    return String.format("[Echec] %s : %s%s", failure.getTestIdentifier().getDisplayName(), msg, loc);
                }).collect(Collectors.toList());
    }

    private void deleteDirectory(Path path) {
        try {
            if (path != null && Files.exists(path)) {
                try (var walk = Files.walk(path)) {
                    walk.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
                }
            }
        } catch (IOException ignored) {}
    }

    private void writeJavaFile(Path dir, String className, String code) throws IOException {
        StringBuilder sb = new StringBuilder();
        if (!code.contains("import java.util.*;")) sb.append("import java.util.*;\n");
        if (className.endsWith("Test") && !code.contains("org.junit.jupiter.api.Test")) {
            sb.append("import org.junit.jupiter.api.*;\nimport static org.junit.jupiter.api.Assertions.*;\n");
        }
        sb.append(code);
        Files.writeString(dir.resolve(className + ".java"), sb.toString());
    }

    private String extractClassName(String code) {
        var matcher = java.util.regex.Pattern.compile("(class|interface|record)\\s+(\\w+)").matcher(code);
        return matcher.find() ? matcher.group(2) : null;
    }

    private String removePackage(String code) {
        return code.replaceAll("package\\s+.*;", "");
    }
}