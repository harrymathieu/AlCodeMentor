package fr.umlv.m1.dto;

import java.util.Objects;

public record SubmissionSetFeedbackDTO(Long submissionId, String feedback) {
    public SubmissionSetFeedbackDTO{
        Objects.requireNonNull(feedback);
    }
}
