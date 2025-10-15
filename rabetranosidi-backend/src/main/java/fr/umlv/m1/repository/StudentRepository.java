package fr.umlv.m1.repository;

import fr.umlv.m1.model.Student;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StudentRepository implements PanacheRepository<Student> {
  // Hérite déjà de findAll(), persist(), deleteById() etc.
}
