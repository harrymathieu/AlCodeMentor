package fr.umlv.m1.dto;
import java.util.List;

public record ExecutionResult(
    boolean compiled,           // Est-ce que ça a compilé ?
    String compilationOutput,   // Erreurs du compilateur (si échec)
    boolean testsPassed,        // Est-ce que les tests sont verts ?
    List<String> testFailures   // Liste des tests échoués
) {}