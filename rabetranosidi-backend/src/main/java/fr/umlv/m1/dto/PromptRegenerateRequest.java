package fr.umlv.m1.dto;

import java.util.Objects;

public record PromptRegenerateRequest(String textPrompt) {
    public PromptRegenerateRequest {
        Objects.requireNonNull(textPrompt);
    }
}
