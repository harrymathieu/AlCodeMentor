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


    public void setStudent(Student student) {
      this.student = student;
    }
    public Student getStudent() {
      return student;
    }
    public void setExercice(Exercice exercice) {
      this.exercice = exercice;
    }
    public Exercice getExercice() {
      return exercice;
    }
    public void setCodeSoumis(String codeSoumis) {
      this.codeSoumis = codeSoumis;
    }
    public String getCodeSoumis() {
      return codeSoumis;
    }
    public void setStatut(String statut) {
      this.statut = statut;
    }
    public String getStatut() {
      return statut;
    }

    public void setNote(int note) {
      this.note = note;
    }
    public int getNote() {
      return note;
    }
    public void setRetourTests(String retourTests) {
      this.retourTests = retourTests;
    }
    public String getRetourTests() {
      return retourTests;
    }
    public void setDateSoumission(LocalDateTime dateSoumission) {
      this.dateSoumission = dateSoumission;
    }
}
