package fr.umlv.m1.dto;


import jakarta.ws.rs.QueryParam;


public record ExerciseRequest(
        @QueryParam("professorId") Long professorId,
        @QueryParam("difficulty") String difficulty
) {}