package fr.umlv.m1.dto;
import java.util.List;

public record ExecutionResult(
    boolean compiled,
    String compilationOutput,
    boolean testsPassed,
    List<String> testFailures
) {}