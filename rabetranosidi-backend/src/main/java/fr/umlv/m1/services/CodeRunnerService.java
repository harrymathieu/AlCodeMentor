package fr.umlv.m1.services;

import fr.umlv.m1.dto.ExecutionResult;
import jakarta.enterprise.context.ApplicationScoped;
import org.junit.platform.launcher.*;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import javax.tools.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

@ApplicationScoped
public class CodeRunnerService {



    /**
     * Compile et exécute la solution contre les tests.
     * @param solutionCode Le code de la classe (ex: Calculator)
     * @param testCode Le code du test (ex: CalculatorTest)
     * @return Le résultat de l'exécution
     */
    public ExecutionResult compileAndTest(String solutionCode, String testCode) {
        Path tempDir = null;
        try {
            // 1. Création d'un dossier temporaire unique pour cette exécution
            tempDir = Files.createTempDirectory("java-runner-");

            // 2. Extraction des noms de classes (Hypothèse: le code est bien formé)
            String solutionClassName = extractClassName(solutionCode);
            String testClassName = extractClassName(testCode);

            if (solutionClassName == null || testClassName == null) {
                return new ExecutionResult(false, "Impossible de trouver le nom de la classe public class X {...", false, List.of());
            }

            // 3. Écriture des fichiers .java sur le disque
            // IMPORTANT : On retire les packages pour simplifier la compilation dynamique
            writeJavaFile(tempDir, solutionClassName, removePackage(solutionCode));
            writeJavaFile(tempDir, testClassName, removePackage(testCode));

            // 4. Compilation
            String compilationErrors = compile(tempDir);
            if (!compilationErrors.isEmpty()) {
                return new ExecutionResult(false, compilationErrors, false, List.of());
            }

            // 5. Exécution des Tests JUnit
            return runJUnitTests(tempDir, testClassName);

        } catch (Exception e) {
            e.printStackTrace();
            return new ExecutionResult(false, "Erreur interne: " + e.getMessage(), false, List.of());
        } finally {
            // Nettoyage (optionnel mais recommandé)
            deleteDirectory(tempDir);
        }
    }

    // À ajouter dans CodeRunnerService.java


    private void deleteDirectory(Path path) {
        try {
            if (Files.exists(path)) {
                try (var walk = Files.walk(path)) {
                    walk.sorted(Comparator.reverseOrder())
                            .map(Path::toFile)
                            .forEach(File::delete);
                }
            }
        } catch (IOException e) {
            System.err.println("Impossible de supprimer le dossier temporaire : " + e.getMessage());
        }
    }

    private String compile(Path tempDir) throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

        // On récupère tous les fichiers .java du dossier temporaire
        File[] javaFiles = tempDir.toFile().listFiles((d, name) -> name.endsWith(".java"));
        Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(Arrays.asList(javaFiles));

        // CONSTRUCTION DU CLASSPATH
        // C'est l'étape critique : le compilateur doit connaître JUnit et tes libs actuelles
        String classpath = System.getProperty("java.class.path");
        List<String> options = Arrays.asList("-classpath", classpath, "-d", tempDir.toString());

        JavaCompiler.CompilationTask task = compiler.getTask(
                null, fileManager, diagnostics, options, null, compilationUnits);

        boolean success = task.call();
        fileManager.close();

        if (success) {
            return "";
        } else {
            // AMÉLIORATION : On précise le FICHIER source concerné
            return diagnostics.getDiagnostics().stream()
                    .map(d -> {
                        String sourceName = (d.getSource() != null) ? d.getSource().getName() : "Unknown";
                        // On nettoie le chemin pour ne garder que "MaClasse.java"
                        sourceName = sourceName.substring(sourceName.lastIndexOf(File.separator) + 1);

                        return String.format("[Erreur Compilation] Fichier: %s | Ligne: %d | Message: %s",
                                sourceName,
                                d.getLineNumber(),
                                d.getMessage(Locale.ENGLISH));
                    })
                    .collect(Collectors.joining("\n"));
        }
    }

    private ExecutionResult runJUnitTests(Path tempDir, String testClassName) throws Exception {
        // Création d'un ClassLoader qui pointe vers notre dossier temporaire + le classpath actuel
        URL[] urls = { tempDir.toUri().toURL() };
        try (URLClassLoader classLoader = new URLClassLoader(urls, Thread.currentThread().getContextClassLoader())) {
            
            // Chargement de la classe de Test compilée
            Class<?> loadedTestClass = classLoader.loadClass(testClassName);

            // Configuration du lanceur JUnit
            LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                    .selectors(selectClass(loadedTestClass))
                    .build();

            Launcher launcher = LauncherFactory.create();
            SummaryGeneratingListener listener = new SummaryGeneratingListener();
            launcher.registerTestExecutionListeners(listener);

            // Lancement !
            launcher.execute(request);

            // Analyse des résultats
            var summary = listener.getSummary();
            boolean passed = summary.getTestsFailedCount() == 0 && summary.getTestsFoundCount() > 0;

            List<String> failures = summary.getFailures().stream()
                    .map(failure -> {
                        Throwable exception = failure.getException();
                        String testName = failure.getTestIdentifier().getDisplayName();

                        // 1. Récupérer un message même si getMessage() est null (ex: NullPointerException)
                        String message = exception.getMessage();
                        if (message == null || message.isBlank()) {
                            message = exception.getClass().getSimpleName(); // Affiche "NullPointerException" au lieu de rien
                        }

                        // 2. Récupérer la ligne du crash dans le code de l'étudiant
                        // On filtre la stacktrace pour trouver la première ligne qui ne vient pas de JUnit ou Java interne
                        StackTraceElement relevantTrace = Arrays.stream(exception.getStackTrace())
                                .filter(el -> el.getClassName().equals(testClassName) || !el.getClassName().startsWith("org.junit"))
                                .findFirst()
                                .orElse(null);

                        String location = (relevantTrace != null)
                                ? " (at line " + relevantTrace.getLineNumber() + " in " + relevantTrace.getMethodName() + ")"
                                : "";

                        return String.format("[Echec Test] %s : %s%s", testName, message, location);
                    })
                    .collect(Collectors.toList());

            return new ExecutionResult(true, "Compilation OK", passed, failures);
        }
    }

    // --- Utilitaires ---


    private void writeJavaFile(Path dir, String className, String code) throws IOException {

        StringBuilder newCode = new StringBuilder();

        // 1. Gestion des imports java.util
        // On l'ajoute si le joker '*' n'est pas présent, même s'il y a déjà des imports spécifiques.
        if (!code.contains("import java.util.*;")) {
            newCode.append("import java.util.*;\n");
        }

        // 2. Gestion des imports JUnit (uniquement pour les tests)
        if (className.endsWith("Test")) {
            // On vérifie s'il manque l'import principal ou les assertions statiques
            if (!code.contains("org.junit.jupiter.api.Test") || !code.contains("org.junit.jupiter.api.Assertions")) {
                newCode.append("import org.junit.jupiter.api.*;\n");
                newCode.append("import static org.junit.jupiter.api.Assertions.*;\n");
            }
        }

        // 3. On colle le code original en dessous
        newCode.append(code);

        // 4. (DEBUG) On loggue pour vérifier ce qu'on écrit vraiment sur le disque
        String finalCode = newCode.toString();
        // Log.info("Ecriture du fichier " + className + " :\n" + finalCode.substring(0, Math.min(finalCode.length(), 200)) + "...");

        Files.writeString(dir.resolve(className + ".java"), finalCode);
    }

    private String extractClassName(String code) {
        // Regex simple pour trouver "class MaClasse"
        var matcher = java.util.regex.Pattern.compile("(class|interface|record)\\s+(\\w+)").matcher(code);
        return matcher.find() ? matcher.group(2) : null;
    }

    private String removePackage(String code) {
        // On retire la ligne "package xyz;" car on compile à la racine du dossier temp
        return code.replaceAll("package\\s+.*;", "");
    }
}