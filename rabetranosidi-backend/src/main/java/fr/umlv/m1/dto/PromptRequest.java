package fr.umlv.m1.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Objects;

/**
 * @param professorId TODO : use something else than example (deprecated)
 */ //change record , ensuite anglais
public record PromptRequest(@Schema(example = "Créer un exercice sur les boucles en Java") String textPrompt,
                            @Schema(example = "1") long professorId) {
    public PromptRequest{
        Objects.requireNonNull(textPrompt);
    }
}



