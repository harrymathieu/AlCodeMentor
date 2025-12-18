package fr.umlv.m1.services;

import fr.umlv.m1.dto.ExecutionResult;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class CodeRunnerServiceTest {

    @Inject CodeRunnerService runnerService;

    @Test
    void testSimpleCompilationAndExecution() {
        String code = """
            public class Calcul {
                public int sum(int a, int b) { return a + b; }
            }
            """;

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

        assertTrue(res.compiled(), "Le code devrait compiler\nErreurs: " + res.compilationOutput());
        assertTrue(res.testsPassed(), "Les tests devraient passer");
        assertEquals(0, res.testFailures().size());
    }
    
    @Test
    void testCompilationError() {
        String code = "public class A { ERREUR SYNTAXE }";
        String test = "class ATest {}";
        
        ExecutionResult res = runnerService.compileAndTest(code, test);
        
        assertFalse(res.compiled());
        assertFalse(res.compilationOutput().isEmpty());
    }
}