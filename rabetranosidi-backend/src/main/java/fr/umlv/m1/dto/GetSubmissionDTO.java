package fr.umlv.m1.dto;

import jakarta.ws.rs.QueryParam;

public record GetSubmissionDTO (@QueryParam("professorId") Long studentId, @QueryParam("professorId") Long exerciseId){

}