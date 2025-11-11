package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Submission;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.StudentRepository;
import fr.umlv.m1.repository.SubmissionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class SubmissionService {
    @Inject
    SubmissionRepository repository;

    @Inject
    StudentRepository studentRepository;

    @Inject
    ExerciseRepository exerciseRepository;

    public List<Submission> listAll(){ return repository.listAll(); }

    public List<Submission> getByStudent(Long studentId) {
        return repository.findByStudentId(studentId);
    }

    public List<Submission> getByExercise(Long exerciseId) {
        return repository.findByExerciseId(exerciseId);
    }

    public Submission findSubmission(Long studentId, Long exerciseId) {
        return repository.findSubmission(studentId, exerciseId);
    }




    @Transactional
    public Submission add(Long studentId, Long exerciseId, String codeSubmit){
        Student student = studentRepository.findById(studentId);
        Exercise exercise = exerciseRepository.findById(exerciseId);
        var s = new Submission();
        s.setStudent(student);
        s.setExercise(exercise);
        s.setCodeSubmit(codeSubmit);
        s.setStatus("ENVOYE");
        repository.persist(s);
        return s;
    }

    //@Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }
}