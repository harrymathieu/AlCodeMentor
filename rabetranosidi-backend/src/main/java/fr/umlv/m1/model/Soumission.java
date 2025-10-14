package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Soumission extends PanacheEntity {
    @ManyToOne
    private Etudiant etudiant;

    @ManyToOne
    private Exercice exercice;

    @Column(length = 10000)
    private String codeSoumis;

    private String statut;  // "ENVOYÉ", "RÉUSSI", "ÉCHEC"
    private int note;       // 0 à 100
    @Column(length = 5000)
    private String retourTests; // résumé (feedback)

    private LocalDateTime dateSoumission = LocalDateTime.now();
}
