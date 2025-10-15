package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Soumission extends PanacheEntity {
    @ManyToOne
    private Student student;

    @ManyToOne
    private Exercice exercice;

    @Column(length = 10000)
    private String codeSoumis;

    private String statut;  // "ENVOYÉ", "RÉUSSI", "ÉCHEC"
    private int note;
    @Column(length = 5000)
    private String retourTests;

    private LocalDateTime dateSoumission = LocalDateTime.now();
}
