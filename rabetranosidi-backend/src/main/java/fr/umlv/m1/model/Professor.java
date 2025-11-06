package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Schema(description = "Professeur")
public class Professor extends PanacheEntity {
    @Schema(example = "Forax")
    private String lastname;
    @Schema(example = "Rémi")
    private String firstname;

    @OneToMany(mappedBy = "professor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Exercise> exercises = new ArrayList<>();

    public Professor() {
    }

    public Professor(String lastname, String firstname) {
        Objects.requireNonNull(firstname);
        Objects.requireNonNull(lastname);
        this.lastname = lastname;
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastName) {
        this.lastname = Objects.requireNonNull(lastName);
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String v) {
        this.firstname = v;
    }
}
