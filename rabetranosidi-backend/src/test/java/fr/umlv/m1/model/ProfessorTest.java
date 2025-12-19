package fr.umlv.m1.model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class ProfessorTest {

    private final EntityManager em;

    @Inject
    public ProfessorTest(EntityManager em) {
        this.em = em;
    }

    @Test
    void shouldRequireName() {
        assertThrows(NullPointerException.class, () -> new Professor(null, "Remi"));
    }

    @Test
    @Transactional
    void shouldPersistProfessorWithExercises() {
        // 1. Création
        Professor prof = new Professor("Forax", "Remi");
        Exercise exo = new Exercise("Threads", "Sujet Threads", "M1");
        
        // Gestion de la relation bidirectionnelle
        prof.getExercises().add(exo);
        exo.setProfessor(prof);

        // 2. Persistance (CascadeType.ALL)
        em.persist(prof);
        em.flush();
        em.clear();

        // 3. Vérification
        Professor loadedProf = em.find(Professor.class, prof.getId());
        assertNotNull(loadedProf);
        assertEquals(1, loadedProf.getExercises().size());
        
        Exercise loadedExo = loadedProf.getExercises().get(0);
        assertEquals("Threads", loadedExo.getTitle());
        assertEquals("Forax", loadedExo.getProfessor().getLastname());
    }
}