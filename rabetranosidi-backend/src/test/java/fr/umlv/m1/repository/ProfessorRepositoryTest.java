package fr.umlv.m1.repository;

import fr.umlv.m1.model.Professor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ProfessorRepositoryTest {

    private final EntityManager em;

    // ✅ Injection par constructeur
    public ProfessorRepositoryTest(EntityManager em) {
        this.em = Objects.requireNonNull(em);
    }

    public void persist(Professor professor) {
        em.persist(professor);
    }

    public Professor findById(Long id) {
        return em.find(Professor.class, id);
    }

    public List<Professor> listAll() {
        return em.createQuery("SELECT p FROM Professor p", Professor.class).getResultList();
    }
}