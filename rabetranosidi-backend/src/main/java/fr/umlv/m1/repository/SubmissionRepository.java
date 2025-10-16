package fr.umlv.m1.repository;


import fr.umlv.m1.model.Submission;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class SubmissionRepository implements PanacheRepository<Submission> {
    public List<Submission> findByStudentId(Long studentId) {
        return find("student.id", studentId).list();
    }

    public List<Submission> findByExerciseId(Long exerciseId) {
        return find("student.id", exerciseId).list();
    }

    public Submission findSubmission(Long studentId, Long exerciseId) {
        return find("student.id = ?1 and exercise.id = ?2", studentId, exerciseId).firstResult();
    }
}

