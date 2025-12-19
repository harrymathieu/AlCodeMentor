package fr.umlv.m1.services;

import fr.umlv.m1.dto.ExecutionResult;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class CodeRunnerServiceTest {

    // Champ final
    private final CodeRunnerService runnerService;

    // ✅ Injection par constructeur (Consigne respectée)
    @Inject
    public CodeRunnerServiceTest(CodeRunnerService runnerService) {
        this.runnerService = runnerService;
    }

    @Test
    void testSimpleCompilationAndExecution() {
        // Code source valide
        String code = """
            public class Calcul {
                public int sum(int a, int b) { return a + b; }
            }
            """;

        // Test unitaire valide
        String test = """
            import org.junit.jupiter.api.Test;
            import static org.junit.jupiter.api.Assertions.*;
            
            public class CalculTest {
                @Test
                public void testSum() {
                    assertEquals(4, new Calcul().sum(2, 2));
                }
            }
            """;

        ExecutionResult res = runnerService.compileAndTest(code, test);

        // Assertions standards JUnit 5
        assertTrue(res.compiled(), "Le code devrait compiler\nErreurs: " + res.compilationOutput());
        assertTrue(res.testsPassed(), "Les tests devraient passer");
        assertEquals(0, res.testFailures().size());
    }

    @Test
    void testCompilationError() {
        String code = "public class A { ERREUR SYNTAXE }";
        String test = "class ATest {}";

        ExecutionResult res = runnerService.compileAndTest(code, test);

        // On s'attend à ce que ça échoue
        assertFalse(res.compiled(), "La compilation aurait dû échouer");
        assertFalse(res.compilationOutput().isEmpty(), "Il doit y avoir des erreurs de compilation");
    }
}