package fr.umlv.m1.repository;

import fr.umlv.m1.model.Student;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
public class StudentRepository {

    @Inject
    EntityManager em;

    public void persist(Student student) {
        em.persist(student);
    }

    public Student findById(Long id) {
        return em.find(Student.class, id);
    }

    public List<Student> listAll() {
        return em.createQuery("SELECT s FROM Student s", Student.class).getResultList();
    }

    public void deleteById(Long id) {
        Student s = findById(id);
        if (s != null) {
            em.remove(s);
        }
    }
}