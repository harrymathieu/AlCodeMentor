package fr.umlv.m1.model;

import jakarta.persistence.*;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Schema(description = "Professeur")
public class Professor { // ❌ Plus de 'extends PanacheEntity'

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "professor_seq")
    @SequenceGenerator(name = "professor_seq", sequenceName = "professor_seq", allocationSize = 1)
    public Long id; // ✅ Ajout manuel de l'ID

    @Schema(examples = {"Forax"})
    private String lastname;
    @Schema(examples = {"Rémi"})
    private String firstname;

    @OneToMany(mappedBy = "professor", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Exercise> exercises = new ArrayList<>();

    public Professor() {}

    public Professor(String lastname, String firstname) {
        Objects.requireNonNull(firstname);
        Objects.requireNonNull(lastname);
        this.lastname = lastname;
        this.firstname = firstname;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLastname() { return lastname; }
    public void setLastname(String lastName) { this.lastname = Objects.requireNonNull(lastName); }

    public String getFirstname() { return firstname; }
    public void setFirstname(String v) { this.firstname = v; }

    public List<Exercise> getExercises() { return exercises; }
    public void setExercises(List<Exercise> exercises) { this.exercises = exercises; }
}