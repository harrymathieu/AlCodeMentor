package fr.umlv.m1.services;

import fr.umlv.m1.model.Professor;
import fr.umlv.m1.repository.ProfessorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ProfessorService {
    @Inject
    ProfessorRepository repo;

    public List<Professor> listAll(){ return repo.listAll(); }

    @Transactional
    public Professor add(String lastname, String firstname){
        Objects.requireNonNull(lastname);
        Objects.requireNonNull(firstname);
        for( var professor : repo.listAll()){
            if(professor.getLastname().equals(lastname) && professor.getFirstname().equals(firstname)){
                return professor;
            }
        }
        var p = new Professor(lastname, firstname);
        repo.persist(p);
        return p;
    }

    public Professor getProfessorByID(Long id){
        return repo.findById(id);
    }
}