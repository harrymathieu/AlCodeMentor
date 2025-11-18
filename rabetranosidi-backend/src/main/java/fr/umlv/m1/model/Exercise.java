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
    private String title;
    @Column(length = 5000)
    private String statement;
    @Schema(example = "M1")
    private String difficulty; // L1..M2
    @Column(length = 10000)
    private String skeletonCode;
    @Column(length = 10000)
    private String solutionExample;
    private String testUnitary;
    @ManyToOne
    private Professor professor;

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL)
    private List<Submission> submission;

    @Column(nullable = false)
    private boolean validated = false;

    public Exercise() {
    }

    public Exercise(String t, String s, String d) {
        this.title = t;
        this.statement = s;
        this.difficulty = d;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String v) {
        this.title = v;
    }

    public String getStatement() {
        return statement;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getTestUnitary() {return testUnitary;}

    public boolean getValidated() {return validated; };

    public void setDifficulty(String difficulty) {
        this.difficulty = Objects.requireNonNull(difficulty);
    }

    public void setStatement(String v) {
        this.statement = v;
    }

    
    public String getSkeletonCode() {
        return skeletonCode;
    }

    public void setSkeletonCode(String v) {
        this.skeletonCode = v;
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
    public void settestUnitary(String t) {this.testUnitary=t;}

    public void setvalidated(boolean validated) {this.validated = validated;}
}
