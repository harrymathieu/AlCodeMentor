package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Entity
@Schema(description = "Message (prompt) envoyé au LLM")
public class Prompt extends PanacheEntity {
    @Column(length = 5000, nullable = false)
    @Schema(example = "Crée un exercice de Java sur les threads niveau M1")
    private String textePrompt;

    @Column(length = 10000) @Schema(hidden = true)
    private String responseLLM
;

    @Schema(hidden = true)  private String modeleLLM = "JLama local";
    @Schema(hidden = true)  private LocalDateTime dateGeneration = LocalDateTime.now();

    @ManyToOne @Schema(hidden = true) private Exercise exercise;
    @ManyToOne @Schema(hidden = true) private Professor professor;

    public Prompt() {}
    public Prompt(String textePrompt){ this.textePrompt=textePrompt; }

    public String getTextePrompt(){return textePrompt;}
    public void setTextePrompt(String v){this.textePrompt=v;}
    public String getResponseLLM(){return responseLLM;}
    public void setResponseLLM(String v){this.responseLLM =v;}
    public String getModeleLLM(){return modeleLLM;}
    public void setModeleLLM(String v){this.modeleLLM=v;}
    public LocalDateTime getDateGeneration(){return dateGeneration;}
    public void setDateGeneration(LocalDateTime v){this.dateGeneration=v;}
    public Exercise getExercice(){return exercise;}
    public void setExercice(Exercise v){this.exercise =v;}
    public Professor getProfessor(){return professor;}
    public void setProfessor(Professor v){this.professor=v;}
}