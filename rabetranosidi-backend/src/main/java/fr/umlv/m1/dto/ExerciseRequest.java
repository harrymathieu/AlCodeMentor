package fr.umlv.m1.dto;

import jakarta.ws.rs.QueryParam;

public class ExerciseRequest {
    @QueryParam("professorId")
    public Long professorId;

    @QueryParam("difficulty")
    public String difficulty;
}