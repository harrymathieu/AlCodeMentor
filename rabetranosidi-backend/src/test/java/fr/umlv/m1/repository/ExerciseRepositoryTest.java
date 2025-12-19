package fr.umlv.m1.repository;

import fr.umlv.m1.model.Exercise;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects; // ✅ Import nécessaire

@ApplicationScoped
public class ExerciseRepositoryTest {

    // ✅ Champ final (bonne pratique)
    private final EntityManager em;

    // ✅ Injection par constructeur
    public ExerciseRepositoryTest(EntityManager em) {
        this.em = Objects.requireNonNull(em, "EntityManager cannot be null");
    }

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