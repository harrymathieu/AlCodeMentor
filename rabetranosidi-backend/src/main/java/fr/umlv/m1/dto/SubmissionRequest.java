package fr.umlv.m1.dto;

import java.util.Objects;

public record SubmissionRequest(
        Long studentId,
        Long exerciseId,
        String codeSubmit
) {
    public SubmissionRequest {

    }
}
