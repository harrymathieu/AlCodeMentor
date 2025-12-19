package fr.umlv.m1.repository;

import fr.umlv.m1.model.Submission;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class SubmissionRepositoryTest {

    private final EntityManager em;

    // ✅ Injection par constructeur
    // J'ai retiré les injections inutiles (Repo) et la dépendance circulaire
    public SubmissionRepositoryTest(EntityManager em) {
        this.em = Objects.requireNonNull(em);
    }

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