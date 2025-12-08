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
import jakarta.ws.rs.WebApplicationException;

import java.util.ArrayList;
import java.util.Collections;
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
        var res =new ArrayList<Submission>();
        var exo = exerciseRepository.findById(exerciseId);
        if(exo != null){
            for(var elem : repository.listAll()){
                if(elem.getExercise().equals(exo)){
                    res.add(elem);
                }
            }
            return Collections.unmodifiableList(res);
        }
        return null;
    }

    public Submission findSubmission(Long studentId, Long exerciseId) {
        var exo = exerciseRepository.findById(exerciseId);
        if(exo == null) return null;
        var list = this.getByStudent(studentId);
        for (var elem : list){
            if(elem.getExercise().equals(exo)){
                return elem;
            }
        }
        return null;
    }

    public Submission getById(Long id){
        return repository.findById(id);
    }

    public boolean addFeedBack(Long subId, String feedback){
        Submission sub = repository.findById(subId);
        if(sub != null){
            sub.setFeedback(feedback);
            return true;
        }
        return false;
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

    @Transactional
    public Submission addFeedback(Long id, String feedback) {
        Submission sub = Submission.findById(id);
        if (sub == null) throw new WebApplicationException("Submission not found", 404);
        sub.setFeedback(feedback);
        return sub;
    }


    @Transactional
    public void deleteSubmissionsByExercise(Long exerciseId){
        var submissions = repository.listAll();
        var exercise = exerciseRepository.findById(exerciseId);
        if(submissions != null){
            for(var sub : submissions){
                if(sub.getExercise().equals(exercise)){
                    this.delete(sub.id);
                }
            }
        }
    }


    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    // Methode sauvegarder avec un statut calculé (VALIDE/ECHEC)
    @Transactional
    public Submission createWithStatus(Long studentId, Long exerciseId, String codeSubmit, boolean success) {
        Student student = studentRepository.findById(studentId);
        Exercise exercise = exerciseRepository.findById(exerciseId);

        var s = new Submission();
        s.setStudent(student);
        s.setExercise(exercise);
        s.setCodeSubmit(codeSubmit);

        // On définit le statut selon la réussite des tests
        s.setStatus(success ? "VALIDE" : "ECHEC");

        repository.persist(s);
        return s;
    }
}