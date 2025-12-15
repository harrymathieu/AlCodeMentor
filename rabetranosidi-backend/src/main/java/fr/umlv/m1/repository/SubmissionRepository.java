package fr.umlv.m1.repository;

import fr.umlv.m1.model.Submission;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import fr.umlv.m1.repository.ProfessorRepository;

@ApplicationScoped
public class SubmissionRepository {
    @Inject
    EntityManager em;
    @Inject ExerciseRepository repo;
    @Inject SubmissionRepository submissionRepository;
    @Inject ProfessorRepository professorRepository;

    // --- Méthodes Standard (équivalents Panache) ---

    public void persist(Submission submission) {
        em.persist(submission);
    }

    public Submission findById(Long id) {
        return em.find(Submission.class, id);
    }

    public List<Submission> listAll() {
        return em.createQuery("SELECT s FROM Submission s", Submission.class).getResultList();
    }

    public void deleteById(Long id) {
        Submission s = findById(id);
        if (s != null) {
            em.remove(s);
        }
    }

    // --- Vos Méthodes Personnalisées (Converties en JPQL) ---

    public List<Submission> findByStudentId(Long studentId) {
        return em.createQuery("SELECT s FROM Submission s WHERE s.student.id = :sid", Submission.class)
                .setParameter("sid", studentId)
                .getResultList();
    }

    public List<Submission> findByExerciseId(Long exerciseId) {
        return em.createQuery("SELECT s FROM Submission s WHERE s.exercise.id = :eid", Submission.class)
                .setParameter("eid", exerciseId)
                .getResultList();
    }

    public Submission findSubmission(Long studentId, Long exerciseId) {
        List<Submission> results = em.createQuery(
                        "SELECT s FROM Submission s WHERE s.student.id = :sid AND s.exercise.id = :eid",
                        Submission.class)
                .setParameter("sid", studentId)
                .setParameter("eid", exerciseId)
                .setMaxResults(1)
                .getResultList();

        return results.isEmpty() ? null : results.get(0);
    }
}