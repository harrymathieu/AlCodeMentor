package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Entity
@Schema(description = "Étudiant")
public class Student extends PanacheEntity {
    @Schema(example = "Doe")     private String lastname;
    @Schema(example = "John")    private String firstname;

    public Student() {}
    public Student(String lastname, String firstname) {
        this.lastname = lastname;
        this.firstname = firstname;
    }
    public String getLastname(){return lastname;}
    public void setLastname(String v){this.lastname=v;}
    public String getFirstname(){return firstname;}
    public void setFirstname(String v){this.firstname=v;}
}
