package fr.umlv.m1.dto;

import jakarta.ws.rs.QueryParam;

public record GetSubmissionDTO (@QueryParam("studentId") Long studentId, @QueryParam("exerciseId") Long exerciseId){

}