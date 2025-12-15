package fr.umlv.m1.repository;

import fr.umlv.m1.model.Professor;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
public class ProfessorRepository {

    @Inject
    EntityManager em;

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