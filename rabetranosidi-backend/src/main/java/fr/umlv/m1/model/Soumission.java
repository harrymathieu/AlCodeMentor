package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDateTime;

@Entity
@Schema(description = "Soumission d'un étudiant pour un exercice")
public class Soumission extends PanacheEntity {
    @ManyToOne private Student  student;
    @ManyToOne private Exercice exercice;

    @Column(length = 10000) private String codeSoumis;
    @Schema(example = "ENVOYE") private String statut; // ENVOYE, REUSSI, ECHEC
    private int note;
    @Column(length = 5000) private String retourTests;
    private LocalDateTime dateSoumission = LocalDateTime.now();

    public Soumission() {}
    public Student getStudent(){return student;}          public void setStudent(Student v){this.student=v;}
    public Exercice getExercice(){return exercice;}       public void setExercice(Exercice v){this.exercice=v;}
    public String getCodeSoumis(){return codeSoumis;}     public void setCodeSoumis(String v){this.codeSoumis=v;}
    public String getStatut(){return statut;}             public void setStatut(String v){this.statut=v;}
    public int getNote(){return note;}                    public void setNote(int v){this.note=v;}
    public String getRetourTests(){return retourTests;}   public void setRetourTests(String v){this.retourTests=v;}
    public LocalDateTime getDateSoumission(){return dateSoumission;}
    public void setDateSoumission(LocalDateTime v){this.dateSoumission=v;}
}