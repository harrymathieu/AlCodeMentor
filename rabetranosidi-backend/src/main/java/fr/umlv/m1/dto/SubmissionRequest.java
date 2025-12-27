package fr.umlv.m1.dto;

public record SubmissionRequest(
        Long studentId,
        Long exerciseId,
        String codeSubmit
) {

}
