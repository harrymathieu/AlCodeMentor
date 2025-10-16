package fr.umlv.m1.repository;


import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Professor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProfessorRepository implements PanacheRepository<Professor> { }