package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Entity
public class Prompt extends PanacheEntity {
  @Schema(hidden = true)
  @ManyToOne
  private Exercice exercice; // l'exercice généré via ce prompt

  @Schema(hidden = true)
  @ManyToOne
  private Professor professor; // professeur qui a envoyé le prompt

  @Schema(description = "Texte du prompt envoyé au modèle", example = "Crée un exercice de Java sur les threads niveau M1")
  @Column(length = 5000)
  private String textePrompt;

  @Schema(hidden = true)
  @Column(length = 10000)
  private String reponseLLM; // la réponse générée par le modèle

  @Schema(hidden = true)
  private String modeleLLM;

  @Schema(hidden = true)
  private LocalDateTime dateGeneration = LocalDateTime.now();

  // --- Getters / Setters ---

  public Exercice getExercice() {
    return exercice;
  }

  public void setExercice(Exercice exercice) {
    this.exercice = exercice;
  }

  public Professor getProfessor() {
    return professor;
  }

  public void setProfessor(Professor professor) {
    this.professor = professor;
  }

  public String getTextePrompt() {
    return textePrompt;
  }

  public void setTextePrompt(String textePrompt) {
    this.textePrompt = textePrompt;
  }

  public String getReponseLLM() {
    return reponseLLM;
  }

  public void setReponseLLM(String reponseLLM) {
    this.reponseLLM = reponseLLM;
  }

  public String getModeleLLM() {
    return modeleLLM;
  }

  public void setModeleLLM(String modeleLLM) {
    this.modeleLLM = modeleLLM;
  }

  public LocalDateTime getDateGeneration() {
    return dateGeneration;
  }

  public void setDateGeneration(LocalDateTime dateGeneration) {
    this.dateGeneration = dateGeneration;
  }
}
