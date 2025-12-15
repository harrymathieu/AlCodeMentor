package fr.umlv.m1.services;

import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.StudentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Objects;

import jakarta.enterprise.event.Observes;
import io.quarkus.runtime.StartupEvent;

@ApplicationScoped
public class StudentService {
    @Inject StudentRepository repo;

    public List<Student> listAll(){ return repo.listAll(); }

    @Transactional
    public Student add(String lastname, String firstname){
        Objects.requireNonNull(lastname);
        Objects.requireNonNull(firstname);
        for( var student : repo.listAll()){
            if(student.getLastname().equals(lastname) && student.getFirstname().equals(firstname)){
                return student;
            }
        }
        var s = new Student(lastname, firstname);
        repo.persist(s);
        return s;
    }

    public Student getStudentByID(long id){
        return repo.findById(id);
    }

    @Transactional
    public void delete(Long id){
        repo.deleteById(id);
    }
}
