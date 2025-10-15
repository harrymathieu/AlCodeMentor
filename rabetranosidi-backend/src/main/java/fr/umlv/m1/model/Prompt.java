package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Prompt extends PanacheEntity {
    @ManyToOne
    private Exercice exercice; // l'exo généré via ce prompt

    @ManyToOne
    private Professor professor; // prof qui a envoyé le prompt

    @Column(length = 5000)
    private String textePrompt;

    @Column(length = 10000)
    private String reponseLLM; // la réponse générée

    private String modeleLLM;

    private LocalDateTime dateGeneration = LocalDateTime.now();

    public void setExercice(Exercice exercice) {
      this.exercice = exercice;
    }
    public Exercice getExercice() {
      return exercice;
    }
    public void setProfessor(Professor professor) {
      this.professor = professor;
    }
    public Professor getProfessor() {
      return professor;
    }
    public void setTextePrompt(String textePrompt) {
      this.textePrompt = textePrompt;
    }
    public String getTextePrompt() {
      return textePrompt;
    }
    public void setReponseLLM(String reponseLLM) {
      this.reponseLLM = reponseLLM;
    }
    public String getReponseLLM() {
      return reponseLLM;
    }
    public void setModeleLLM(String modeleLLM) {
      this.modeleLLM = modeleLLM;
    }
    public String getModeleLLM() {
      return modeleLLM;
    }
    public void setDateGeneration(LocalDateTime dateGeneration) {
      this.dateGeneration = dateGeneration;
    }
    public LocalDateTime getDateGeneration() {
      return dateGeneration;
    }

}
