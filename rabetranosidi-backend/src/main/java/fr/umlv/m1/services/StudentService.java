package fr.umlv.m1.services;

import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

import jakarta.enterprise.event.Observes;
import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class StudentService {

  @Inject
  StudentRepository repository;


  @Transactional
  void onStart(@Observes StartupEvent ev) {
    if (repository.listAll().isEmpty()) {
        var e1 = new Student();
        e1.lastname = "RABETRANO";
        e1.firstname = "Mathieu";

        var e2 = new Student();
        e2.lastname = "SIDI";
        e2.firstname = "Mouayad";

        var e3 = new Student();
        e3.lastname = "Forax";
        e3.firstname = "Rémi";

        repository.persist(e1);
        repository.persist(e2);
     }
  }

  public List<Student> listAll() {
    return repository.listAll();
  }

  @Transactional
  public Student add(String nom, String prenom) {
      Student e = new Student();
    e.lastname = nom;
    e.firstname = prenom;
    repository.persist(e);
    return e;
  }

  @Transactional
  public void delete(Long id) {
    repository.deleteById(id);
  }
}

