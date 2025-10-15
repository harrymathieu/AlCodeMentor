package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Entity
public class Student extends PanacheEntity {

  @Schema(hidden = true)
  public Long id;

  @Schema(example = "Doe", description = "Nom de famille de l'étudiant")
  public String lastname;

  @Schema(example = "John", description = "Prénom de l'étudiant")
  public String firstname;

  public Student(String lastname, String firstname) {
    this.lastname = lastname;
    this.firstname = firstname;


  }


  public Student() {

  }
}
