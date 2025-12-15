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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ExerciseService {
    @Inject ExerciseRepository repo;
    @Inject SubmissionRepository submissionRepository;
    @Inject ProfessorRepository professorRepository;

    public Exercise getExerciseBySubmission(Long submissionId){
        if(submissionRepository != null){
            Submission sub = submissionRepository.findById(submissionId);
            return sub != null ? sub.getExercise() : null;
        }
        return null;
    }

    public List<Exercise> listAll(){ return repo.listAll(); }

    public List<Exercise> listExerciseValidated() {
        var res = new ArrayList<Exercise>();
        var exercises = repo.listAll();
        if(exercises != null){
            for(var exo: exercises){
                if(exo.getValidated()){
                    res.add(exo);
                }
            }
            return Collections.unmodifiableList(res);
        }
        return null;
    }

    public List<Exercise> getExercises(Long professorId, String difficulty){
        var res = new ArrayList<Exercise>();
        var list = this.listExerciseValidated();

        if (list == null) return new ArrayList<>();

        for(var exo : list){
            // Utilisation de .getId() pour sécurité
            boolean matchProf = (professorId == null) ||
                    (exo.getProfessor() != null && Objects.equals(exo.getProfessor().getId(), professorId));

            boolean matchDiff = (difficulty == null) ||
                    (exo.getDifficulty() != null && exo.getDifficulty().equals(difficulty));

            if(matchProf && matchDiff){
                res.add(exo);
            }
        }
        return res;
    }

    public Exercise getByID(Long id){
        return repo.findById(id);
    }

    @Transactional
    public Exercise add(String title,
                        String statement,
                        String difficulty,
                        String skeletonCode,
                        String solutionExample,
                        String testUnitary,
                        Long professorId){
        var exo = new Exercise(title, statement, difficulty);
        exo.setSkeletonCode(skeletonCode);
        exo.setSolutionExample(solutionExample);
        exo.settestUnitary(testUnitary);
        exo.setvalidated(true);
        if(professorId != null){
            exo.setProfessor(professorRepository.findById(professorId));
        }
        repo.persist(exo);
        return exo;
    }

    @Transactional
    public void deleteById(Long exerciseID){
        repo.deleteById(exerciseID);
    }

    @Transactional
    public Exercise validate(Long id) {
        Exercise exo = repo.findById(id);
        if (exo == null) {
            throw new NotFoundException("Exercise not found");
        }
        exo.setvalidated(true);
        return exo;
    }
}