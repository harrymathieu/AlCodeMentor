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
    @Inject StudentRepository repo;

    public List<Student> listAll(){ return repo.listAll(); }

    //@Transactional
    public Student add(String lastname, String firstname){
        var s = new Student(lastname, firstname);
        repo.persist(s);
        return s;
    }

    //@Transactional
    public void delete(Long id){ repo.deleteById(id); }
}
