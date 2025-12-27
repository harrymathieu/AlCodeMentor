package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.model.Submission;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.StudentRepository;
import fr.umlv.m1.repository.SubmissionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class SubmissionService {
    @Inject private SubmissionRepository repository;
    @Inject private StudentRepository studentRepository;
    @Inject private ExerciseRepository exerciseRepository;

    public List<Submission> listAll() { return repository.listAll(); }
    public List<Submission> getByStudent(Long id) { return repository.findByStudentId(id); }
    public Submission getById(Long id) { return repository.findById(id); }
    public Submission findSubmission(Long sId, Long eId) { return repository.findSubmission(sId, eId); }

    public List<Submission> getByExercise(Long exerciseId) {
        Exercise exo = exerciseRepository.findById(exerciseId);
        if (exo == null) return null;
        return repository.listAll().stream()
                .filter(s -> s.getExercise().getId().equals(exo.getId()))
                .collect(Collectors.toList());
    }

    @Transactional
    public Submission add(Long studentId, Long exerciseId, String codeSubmit) {
        return createSubmission(studentId, exerciseId, codeSubmit, "ENVOYE");
    }

    @Transactional
    public void createWithStatus(Long sId, Long eId, String code, boolean success) {
        createSubmission(sId, eId, code, success ? "VALIDE" : "ECHEC");
    }

    private Submission createSubmission(Long sId, Long eId, String code, String status) {
        Student s = studentRepository.findById(sId);
        Exercise e = exerciseRepository.findById(eId);
        Submission sub = new Submission();
        sub.setStudent(s);
        sub.setExercise(e);
        sub.setCodeSubmit(code);
        sub.setStatus(status);
        repository.persist(sub);
        return sub;
    }

    @Transactional
    public Submission addFeedback(Long id, String feedback) {
        Submission sub = repository.findById(id);
        if (sub == null) throw new WebApplicationException("Submission not found", 404);
        sub.setFeedback(feedback);
        return sub;
    }

    @Transactional
    public boolean addFeedBack(Long subId, String feedback) {
        return addFeedback(subId, feedback) != null;
    }

    @Transactional
    public void deleteSubmissionsByExercise(Long exerciseId) {
        List<Long> idsToDelete = repository.listAll().stream()
                .filter(s -> s.getExercise().getId().equals(exerciseId))
                .map(Submission::getId)
                .toList();
        idsToDelete.forEach(id -> repository.deleteById(id));
    }

    @Transactional
    public void delete(Long id) { repository.deleteById(id); }
}