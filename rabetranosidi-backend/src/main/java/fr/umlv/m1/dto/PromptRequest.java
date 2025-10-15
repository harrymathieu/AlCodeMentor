package fr.umlv.m1.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Objects;

public class PromptRequest {
  @Schema(example = "Créer un exercice sur les boucles en Java")
  public String textePrompt;

  @Schema(example = "1")
  public Long professeurId;

  public PromptRequest(String textePrompt, Long professeurId) {
    Objects.requireNonNull(textePrompt);
    Objects.requireNonNull(professeurId);
    this.textePrompt = textePrompt;
    this.professeurId = professeurId;
  }
}