package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Objects;

@Entity
@Schema(description = "Étudiant")
public class Student extends PanacheEntity {
    @Schema(example = "Doe")     private String lastname;
    @Schema(example = "John")    private String firstname;

    public Student() {}
    public Student(String lastname, String firstname) {
      Objects.requireNonNull(firstname);
      Objects.requireNonNull(lastname);
      this.lastname = lastname;
      this.firstname = firstname;
    }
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
