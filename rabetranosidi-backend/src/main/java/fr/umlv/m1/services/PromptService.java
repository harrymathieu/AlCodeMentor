package fr.umlv.m1.services;

import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class PromptService {

  public List<Prompt> listAll() {
    return Prompt.listAll();
  }

  @Transactional
  public Prompt add(String textePrompt, String reponseLLM, String modeleLLM, Long exerciceId, Long professeurId) {
    var p = new Prompt();
    p.setTextePrompt(textePrompt);
    p.setReponseLLM(reponseLLM);
    p.setModeleLLM(modeleLLM);
    p.setExercice(Exercice.findById(exerciceId));
    p.setProfessor(Professor.findById(professeurId));
    p.persist();
    return p;
  }

  @Transactional
  public void delete(Long id) {
    Prompt.deleteById(id);
  }
}