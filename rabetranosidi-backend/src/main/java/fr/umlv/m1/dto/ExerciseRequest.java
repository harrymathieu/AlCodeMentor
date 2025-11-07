package fr.umlv.m1.dto;


import jakarta.ws.rs.QueryParam;

import java.util.Objects;

public record ExerciseRequest(
        @QueryParam("professorId") Long professorId,
        @QueryParam("difficulty") String difficulty
) {

    public ExerciseRequest {

        Objects.requireNonNull(difficulty, "difficulty must not be null");
    }
}