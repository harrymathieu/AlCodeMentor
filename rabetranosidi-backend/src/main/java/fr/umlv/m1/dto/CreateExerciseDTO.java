package fr.umlv.m1.dto;

import java.util.Objects;

public record CreateExerciseDTO(String title, String statement, String difficulty, String skeletonCode, String solutionExample,String testUnitary, long professorId) {

    public CreateExerciseDTO {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(statement, "statement must not be null");
        Objects.requireNonNull(difficulty, "difficulty must not be null");
        Objects.requireNonNull(skeletonCode, "skeletonCode must not be null");
        Objects.requireNonNull(solutionExample, "solutionExample must not be null");
        Objects.requireNonNull(testUnitary, "testUnitary must not be null");
        // pas besoin de vérifier professorId (type primitif long)
    }
}
