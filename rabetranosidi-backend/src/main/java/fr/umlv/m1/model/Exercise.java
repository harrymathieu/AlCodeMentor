package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.Objects;

@Entity
@Schema(description = "Exercise")
public class Exercise extends PanacheEntity {
    @Schema(example = "Les threads en Java")
    private String titre;
    @Column(length = 5000)
    private String statement;
    @Schema(example = "M1")
    private String difficulty; // L1..M2
    @Column(length = 10000)
    private String squeletteCode;
    @Column(length = 10000)
    private String solutionExample;

    @ManyToOne
    private Professor professor;

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL)
    private List<Submission> submission;


    public Exercise() {
    }

    public Exercise(String t, String s, String d) {
        this.titre = t;
        this.statement = s;
        this.difficulty = d;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String v) {
        this.titre = v;
    }

    public String getStatement() {
        return statement;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty);
    }

    public void setStatement(String v) {
        this.statement = v;
    }

    
    public String getSqueletteCode() {
        return squeletteCode;
    }

    public void setSqueletteCode(String v) {
        this.squeletteCode = v;
    }

    public String getSolutionExample() {
        return solutionExample;
    }

    public void setSolutionExample(String v) {
        this.solutionExample = v;
    }

    public Professor getProfessor() {
        return professor;
    }

    public void setProfessor(Professor v) {
        this.professor = v;
    }

}
