package fr.umlv.m1.model;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class StudentTest {

    private final EntityManager em;

    // ✅ Injection par constructeur (Respect de la consigne)
    @Inject
    public StudentTest(EntityManager em) {
        this.em = em;
    }

    @Test
    void shouldThrowExceptionIfFirstnameIsNull() {
        // Vérification de l'invariant (Unit Test)
        assertThrows(NullPointerException.class, () -> new Student("Doe", null));
    }

    @Test
    void shouldThrowExceptionIfLastnameIsNull() {
        assertThrows(NullPointerException.class, () -> new Student(null, "John"));
    }

    @Test
    @Transactional
    void shouldPersistStudent() {
        // 1. Création
        Student student = new Student("Doe", "John");

        // 2. Persistance (Integration Test)
        em.persist(student);
        em.flush();
        em.clear();

        // 3. Vérification
        Student retrieved = em.find(Student.class, student.getId());

        assertNotNull(retrieved, "L'étudiant doit être retrouvé en base");
        assertEquals("John", retrieved.getFirstname());
        assertEquals("Doe", retrieved.getLastname());
        assertNotNull(retrieved.getId());
    }
}