package fr.umlv.m1.repository;

import fr.umlv.m1.model.Exercice;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ExerciceRepository implements PanacheRepository<Exercice> { }