package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Professor extends PanacheEntity {
    private  String name;
    private  String lastname;

    @OneToMany(mappedBy = "professor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Exercice> exercices = new ArrayList<>();

    public Professor(String name, String lastname) {
      this.name = name;
      this.lastname = lastname;

    }

  public Professor() {}


  public String getName(){
      return name;
    }
    public String getLastname(){
      return lastname;
    }

    public void setName(String name) {
      this.name = name;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }
}
