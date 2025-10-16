package fr.umlv.m1.services;
import fr.umlv.m1.model.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.repository.PromptRepository;
import jakarta.inject.Inject;
import io.quarkiverse.langchain4j.jlama.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import io.quarkus.logging.Log;

@ApplicationScoped
public class PromptService {
    @Inject
    PromptRepository repo;

    public List<Prompt> listAll(){ return repo.listAll(); }

    @Transactional
    public Prompt add(String textePrompt){
        var p = new Prompt(textePrompt);
        // professeur auto par défaut (id=1) pour simplifier
        var prof = Professor.findById(1L);
        if (prof != null) p.setProfessor((Professor) prof);
        repo.persist(p);
        return p;
    }

    @Transactional
    public void delete(Long id){ repo.deleteById(id); }
}