package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.repository.ExerciseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ExerciseService {
    @Inject
    ExerciseRepository repo;

    public List<Exercise> listAll(){ return repo.listAll(); }

    public List<Exercise> getExerises(Long professorId, String difficulty){
        var res = new ArrayList<Exercise>();
        var list = repo.listAll();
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

    //@Transactional
    public Exercise add(String titre, String enonce, String difficulte, Long professorId){
        var exo = new Exercise(titre, enonce, difficulte);
        exo.setProfessor(Professor.findById(professorId));
        repo.persist(exo);
        return exo;
    }
}