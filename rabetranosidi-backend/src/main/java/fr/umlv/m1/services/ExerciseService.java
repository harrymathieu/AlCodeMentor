package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Submission;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.ProfessorRepository;
import fr.umlv.m1.repository.SubmissionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class ExerciseService {
    @Inject private ExerciseRepository repo;
    @Inject private SubmissionRepository submissionRepository;
    @Inject private ProfessorRepository professorRepository;

    public Exercise getExerciseBySubmission(Long submissionId) {
        if (submissionRepository == null) return null;
        Submission sub = submissionRepository.findById(submissionId);
        return sub != null ? sub.getExercise() : null;
    }

    public List<Exercise> listAll() { return repo.listAll(); }

    public List<Exercise> listExerciseValidated() {
        if (repo.listAll() == null) return null;
        return repo.listAll().stream()
                .filter(Exercise::getValidated)
                .collect(Collectors.toList());
    }

    public List<Exercise> getExercises(Long professorId, String difficulty) {
        List<Exercise> list = listExerciseValidated();
        if (list == null) return new java.util.ArrayList<>();

        return list.stream()
                .filter(exo -> matches(exo, professorId, difficulty))
                .collect(Collectors.toList());
    }

    private boolean matches(Exercise exo, Long profId, String diff) {
        boolean matchProf = (profId == null) ||
                (exo.getProfessor() != null && Objects.equals(exo.getProfessor().getId(), profId));
        boolean matchDiff = (diff == null) ||
                (exo.getDifficulty() != null && exo.getDifficulty().equals(diff));
        return matchProf && matchDiff;
    }

    public Exercise getByID(Long id) { return repo.findById(id); }

    @Transactional
    public Exercise add(String title, String stmt, String diff, String skel, String sol, String test, Long profId) {
        var exo = new Exercise(title, stmt, diff);
        exo.setSkeletonCode(skel);
        exo.setSolutionExample(sol);
        exo.settestUnitary(test);
        exo.setValidated(true);
        if (profId != null) exo.setProfessor(professorRepository.findById(profId));
        repo.persist(exo);
        return exo;
    }

    @Transactional
    public void deleteById(Long id) { repo.deleteById(id); }

    @Transactional
    public Exercise validate(Long id) {
        Exercise exo = repo.findById(id);
        if (exo == null) throw new NotFoundException("Exercise not found");
        exo.setValidated(true);
        return exo;
    }
}