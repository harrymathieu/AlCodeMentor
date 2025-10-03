package fr.umlv.m1.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Etudiant extends PanacheEntity {
    public String nom;
    public String prenom;
}
