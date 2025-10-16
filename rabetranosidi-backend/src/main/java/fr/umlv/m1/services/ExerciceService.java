package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.repository.ExerciceRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ExerciceService {
    @Inject
    ExerciceRepository repo;

    public List<Exercice> listAll(){ return repo.listAll(); }

    @Transactional
    public Exercice add(String titre, String enonce, String difficulte, Long professorId){
        var exo = new Exercice(titre, enonce, difficulte);
        exo.setProfessor(Professor.findById(professorId));
        repo.persist(exo);
        return exo;
    }
}