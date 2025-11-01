package fr.umlv.m1.services;

import fr.umlv.m1.model.Professor;
import fr.umlv.m1.repository.ProfessorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class ProfessorService {
    @Inject
    ProfessorRepository repo;

    public List<Professor> listAll(){ return repo.listAll(); }

    //@Transactional
    public Professor add(String lastname, String firstname){
        var p = new Professor(lastname, firstname);
        repo.persist(p);
        return p;
    }
}
