package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Exercice extends PanacheEntity {

    private  String titre;

    @Column(length = 5000)
    private String enonce;

    private String difficulte; // L1, L2, L3, M1, M2

    @Column(length = 10000)
    private String squeletteCode;

    @Column(length = 10000)
    private String solutionExemple;

    @ManyToOne
    private Professor professor;

    @OneToMany(mappedBy = "exercice", cascade = CascadeType.ALL)
    private List<Soumission> soumissions;

    @OneToMany(mappedBy = "exercice", cascade = CascadeType.ALL)
    private List<Prompt> prompts;

    public void setTitre(String titre) {
      this.titre = titre;
    }

    public void setEnonce(String enonce) {
      this.enonce = enonce;
    }

    public void setDifficulte(String difficulte) {
      this.difficulte = difficulte;
    }
    public void setSqueletteCode(String squeletteCode) {
      this.squeletteCode = squeletteCode;
    }
    public void setSolutionExemple(String solutionExemple) {
      this.solutionExemple = solutionExemple;
    }
    public void setProfessor(Professor professor) {
      this.professor = professor;
    }

}
