package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Prompt extends PanacheEntity {
    @ManyToOne
    private Exercice exercice; // l'exo généré via ce prompt

    @ManyToOne
    private Professeur professeur; // prof qui a envoyé le prompt

    @Column(length = 5000)
    private String textePrompt;

    @Column(length = 10000)
    private String reponseLLM; // la réponse générée

    private String modeleLLM;

    private LocalDateTime dateGeneration = LocalDateTime.now();

    // getters, setters
}
