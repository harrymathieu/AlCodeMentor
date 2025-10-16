package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.repository.ExerciseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ExerciseService {
    @Inject
    ExerciseRepository repo;

    public List<Exercise> listAll(){ return repo.listAll(); }

    @Transactional
    public Exercise add(String titre, String enonce, String difficulte, Long professorId){
        var exo = new Exercise(titre, enonce, difficulte);
        exo.setProfessor(Professor.findById(professorId));
        repo.persist(exo);
        return exo;
    }
}