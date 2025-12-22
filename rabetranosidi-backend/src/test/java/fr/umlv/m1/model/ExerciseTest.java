package fr.umlv.m1.model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class ExerciseTest {

    private final EntityManager em;

    // ✅ Injection par constructeur (Respect de la consigne)
    @Inject
    public ExerciseTest(EntityManager em) {
        this.em = em;
    }

    @Test
    void shouldThrowExceptionIfDifficultyIsNull() {
        Exercise exercise = new Exercise("Java", "Enoncé", "M1");
        
        // Ton code utilise Objects.requireNonNull dans le setter setDifficulty
        assertThrows(NullPointerException.class, () -> exercise.setDifficulty(null));
    }

    @Test
    @Transactional
    void shouldPersistExercise() {
        // 1. Création
        Exercise exo = new Exercise("Les Threads", "Créer un thread...", "M1");
        exo.setSkeletonCode("class A {}");
        exo.setValidated(true);

        // 2. Persistance
        em.persist(exo);
        em.flush();
        em.clear();

        // 3. Vérification
        Exercise retrieved = em.find(Exercise.class, exo.getId());
        
        assertNotNull(retrieved, "L'exercice doit être retrouvé");
        assertEquals("Les Threads", retrieved.getTitle());
        assertEquals("M1", retrieved.getDifficulty());
        assertTrue(retrieved.getValidated());
        assertNotNull(retrieved.getId());
    }

    @Test
    @Transactional
    void shouldLinkExerciseToProfessor() {
        // 1. Setup
        Professor prof = new Professor("Forax", "Remi");
        Exercise exo = new Exercise("Stream API", "Utiliser flatMap", "M2");
        
        // Relation
        exo.setProfessor(prof);
        prof.getExercises().add(exo);

        // 2. Persistance (via le Professeur car CascadeType.ALL)
        em.persist(prof);
        em.flush();
        em.clear();

        // 3. Vérification
        Exercise retrievedExo = em.createQuery("SELECT e FROM Exercise e WHERE e.title = :t", Exercise.class)
                .setParameter("t", "Stream API")
                .getSingleResult();

        assertNotNull(retrievedExo.getProfessor());
        assertEquals("Forax", retrievedExo.getProfessor().getLastname());
    }
}