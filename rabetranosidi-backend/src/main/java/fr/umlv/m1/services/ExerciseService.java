package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Submission;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.SubmissionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ExerciseService {
    @Inject ExerciseRepository repo;
    @Inject SubmissionRepository submissionRepository;


    public Exercise getExerciseBySubmission(Long submissionId){
        if(submissionRepository != null){
            Submission sub = submissionRepository.findById(submissionId);
            return sub.getExercise();
        }
        return null;
    }

    public List<Exercise> listAll(){ return repo.listAll(); }

    public List<Exercise> listExerciseValidated() {
        //return repo.list("validated", true);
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
        throw new WebApplicationException("No exercises found", 404);
    }

    public List<Exercise> getExercises(Long professorId, String difficulty){
        var res = new ArrayList<Exercise>();
        var list = this.listExerciseValidated();
        if(professorId != null && difficulty != null){
            for(var exo : list){
                if((Objects.equals(exo.getProfessor().id, professorId)) && exo.getDifficulty().equals(difficulty)){
                    res.add(exo);
                }
            }
        }
        else if(difficulty != null){
            for(var exo : list){
                if(exo.getDifficulty().equals(difficulty)){
                    res.add(exo);
                }
            }
        }
        else if(professorId != null){
            for (var exo : list){
                if(exo.getProfessor().id.equals(professorId)){
                    res.add(exo);
                }
            }
        }

        else {
            return this.listAll();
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
            exo.setProfessor(Professor.findById(professorId));
        }
        repo.persist(exo);
        return exo;
    }

    @Transactional
    public void deleteById(Long exerciseID){
        repo.deleteById(exerciseID);
    }
}