package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Entity
@Schema(description = "Exercice")
public class Exercice extends PanacheEntity {
    @Schema(example = "Les threads en Java")  private String titre;
    @Column(length = 5000)                    private String enonce;
    @Schema(example = "M1")                   private String difficulte; // L1..M2
    @Column(length = 10000)                   private String squeletteCode;
    @Column(length = 10000)                   private String solutionExemple;

    @ManyToOne                                 private Professor professor;

    public Exercice() {}
    public Exercice(String t,String e,String d){
        this.titre=t;
        this.enonce=e;
        this.difficulte=d;
    }
    public String getTitre(){return titre;}
    public void setTitre(String v){this.titre=v;}
    public String getEnonce(){return enonce;}
    public void setEnonce(String v){this.enonce=v;}
    public String getDifficulte(){return difficulte;}
    public void setDifficulte(String v){this.difficulte=v;}
    public String getSqueletteCode(){return squeletteCode;}
    public void setSqueletteCode(String v){this.squeletteCode=v;}
    public String getSolutionExemple(){return solutionExemple;}
    public void setSolutionExemple(String v){this.solutionExemple=v;}
    public Professor getProfessor(){return professor;}
    public void setProfessor(Professor v){this.professor=v;}
}
