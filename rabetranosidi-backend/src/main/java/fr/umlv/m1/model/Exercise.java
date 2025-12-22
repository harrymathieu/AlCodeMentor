package fr.umlv.m1.model;

import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Schema(description = "Exercise")
public class Exercise { // ❌ Plus de 'extends PanacheEntity'

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "exercise_seq")
    @SequenceGenerator(name = "exercise_seq", sequenceName = "exercise_seq", allocationSize = 1)
    public Long id; // ✅ Ajout manuel de l'ID

    @Schema(examples = {"Les threads en Java"})
    private String title;

    @Column(length = 5000)
    private String statement;

    @Schema(examples = {"M1"})
    private String difficulty; // L1..M2

    @Column(length = 10000)
    private String skeletonCode;

    @Column(length = 10000)
    private String solutionExample;

    private String testUnitary;

    @ManyToOne
    private Professor professor;

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Submission> submission;

    @Column(nullable = false)
    private boolean validated = false;

    public Exercise() {}

    public Exercise(String t, String s, String d) {
        this.title = t;
        this.statement = s;
        this.difficulty = d;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String v) { this.title = v; }

    public String getStatement() { return statement; }
    public void setStatement(String v) { this.statement = v; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = Objects.requireNonNull(difficulty); }

    public String getTestUnitary() { return testUnitary; }
    public void settestUnitary(String t) { this.testUnitary=t; }

    public boolean getValidated() { return validated; }
    public void setValidated(boolean validated) { this.validated = validated; }

    public String getSkeletonCode() { return skeletonCode; }
    public void setSkeletonCode(String v) { this.skeletonCode = v; }

    public String getSolutionExample() { return solutionExample; }
    public void setSolutionExample(String v) { this.solutionExample = v; }

    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor v) { this.professor = v; }
}