package fr.umlv.m1.repository;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.model.Submission;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class SubmissionRepositoryTest {

    @Inject SubmissionRepository submissionRepository;
    @Inject EntityManager em;

    @Test
    @Transactional
    void testCustomQueries() {
        // 1. Préparation des données (Data Setup)
        Student s = new Student("Wick", "John");
        em.persist(s);

        Exercise e = new Exercise("Kill Process", "...", "L1");
        em.persist(e);

        Submission sub = new Submission();
        sub.setStudent(s);
        sub.setExercise(e);
        sub.setCodeSubmit("System.exit(0);");
        sub.setStatus("ENVOYE");
        em.persist(sub);

        // 2. Test findSubmission (Student ID + Exercise ID)
        Submission found = submissionRepository.findSubmission(s.getId(), e.getId());
        assertNotNull(found, "La soumission doit être trouvée");
        assertEquals("System.exit(0);", found.getCodeSubmit());

        // 3. Test findByStudentId
        List<Submission> list = submissionRepository.findByStudentId(s.getId());
        assertEquals(1, list.size());
        
        // 4. Test cas inexistant
        Submission notFound = submissionRepository.findSubmission(999L, 999L);
        assertNull(notFound);
    }
}