package fr.umlv.m1.model;

import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.time.LocalDateTime;

@Entity
@Schema(description = "Submission d'un étudiant pour un exercice")
public class Submission { // ❌ Plus de 'extends PanacheEntity'

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "submission_seq")
    @SequenceGenerator(name = "submission_seq", sequenceName = "submission_seq", allocationSize = 1)
    public Long id; // ✅ Ajout manuel de l'ID

    @ManyToOne private Student  student;
    @ManyToOne private Exercise exercise;

    @Column(length = 10000) private String codeSubmit;
    @Schema(examples = {"ENVOYE"}) private String status; // ENVOYE, REUSSI, ECHEC
    private int grade;
    @Column(length = 5000) private String feedback;
    private LocalDateTime dateSubmission = LocalDateTime.now();

    public Submission() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent(){return student;}          public void setStudent(Student v){this.student=v;}
    public Exercise getExercise(){return exercise;}       public void setExercise(Exercise v){this.exercise =v;}
    public String getCodeSubmit(){return codeSubmit;}     public void setCodeSubmit(String v){this.codeSubmit=v;}
    public String getStatus(){return status;}             public void setStatus(String v){this.status=v;}
    public int getGrade(){return grade;}                  public void setGrade(int v){this.grade=v;}
    public String getFeedback(){return feedback;}         public void setFeedback(String v){this.feedback=v;}
    public LocalDateTime getDateSubmission(){return dateSubmission;}
    public void setDateSubmission(LocalDateTime v){this.dateSubmission=v;}
}