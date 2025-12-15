package fr.umlv.m1.repository;

import fr.umlv.m1.model.Exercise;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;

@ApplicationScoped
public class ExerciseRepository {

    @Inject
    EntityManager em;

    public void persist(Exercise exercise) {
        em.persist(exercise);
    }

    public Exercise findById(Long id) {
        return em.find(Exercise.class, id);
    }

    public List<Exercise> listAll() {
        return em.createQuery("SELECT e FROM Exercise e", Exercise.class).getResultList();
    }

    public void deleteById(Long id) {
        Exercise e = findById(id);
        if (e != null) {
            em.remove(e);
        }
    }
}