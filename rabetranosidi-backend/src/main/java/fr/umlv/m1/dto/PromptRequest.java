package fr.umlv.m1.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Objects;


public record PromptRequest(@Schema(examples = {"Créer un exercice sur les boucles en Java"}) String textPrompt,
                            @Schema(examples = {"1"}) long professorId) {
    public PromptRequest{
        Objects.requireNonNull(textPrompt);
    }
}



