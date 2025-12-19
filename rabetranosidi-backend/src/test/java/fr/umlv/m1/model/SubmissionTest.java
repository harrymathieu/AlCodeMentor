package fr.umlv.m1.model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class SubmissionTest {

    private final EntityManager em;

    @Inject
    public SubmissionTest(EntityManager em) {
        this.em = em;
    }

    @Test
    @Transactional
    void shouldSaveSubmissionWithLinks() {
        // 1. Préparation (Dépendances)
        Student s = new Student("Lovelace", "Ada");
        Exercise e = new Exercise("Algo", "Statement", "M1");

        em.persist(s);
        em.persist(e);

        // 2. Soumission
        Submission sub = new Submission();
        sub.setStudent(s);
        sub.setExercise(e);
        sub.setCodeSubmit("print('Hello')");
        sub.setDateSubmission(LocalDateTime.now());
        sub.setStatus("ENVOYE");

        em.persist(sub);
        em.flush();
        em.clear();

        // 3. Vérification
        Submission loaded = em.find(Submission.class, sub.getId());

        assertNotNull(loaded);
        assertEquals("Ada", loaded.getStudent().getFirstname());
        assertEquals("Algo", loaded.getExercise().getTitle());
        assertEquals("ENVOYE", loaded.getStatus());
        assertTrue(loaded.getCodeSubmit().contains("Hello"));
    }
}