package fr.umlv.m1.model;

import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.Objects;

@Entity
@Schema(description = "Étudiant")
public class Student { // ❌ Plus de 'extends PanacheEntity'

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_seq")
    @SequenceGenerator(name = "student_seq", sequenceName = "student_seq", allocationSize = 1)
    public Long id; // ✅ Ajout manuel de l'ID

    @Schema(examples = {"Doe"})     private String lastname;
    @Schema(examples = {"John"})    private String firstname;

    public Student() {}
    public Student(String lastname, String firstname) {
        Objects.requireNonNull(firstname);
        Objects.requireNonNull(lastname);
        this.lastname = lastname;
        this.firstname = firstname;
    }

    // Getter/Setter pour ID
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLastname(){return lastname;}
    public void setLastname(String v){
        Objects.requireNonNull(v);
        this.lastname=v;
    }
    public String getFirstname(){
        Objects.requireNonNull(firstname);
        return firstname;
    }
    public void setFirstname(String v){
        Objects.requireNonNull(v);
        this.firstname=v;
    }
}