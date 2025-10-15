package fr.umlv.m1.services;
import fr.umlv.m1.model.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.umlv.m1.model.Exercice;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import jakarta.inject.Inject;
import io.quarkiverse.langchain4j.jlama.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import io.quarkus.logging.Log;

@ApplicationScoped
public class PromptService {

  @Inject
  LLMService llm; //  The service for call LLm local

  @Inject
  ObjectMapper objectMapper; //Injected automatically for quarkus

  public List<Prompt> listAll() {
    return Prompt.listAll();
  }

  @Transactional
  public Prompt add(String textePrompt) {
    var p = new Prompt();
    p.setTextePrompt(textePrompt);

    //  1. Trouver ou créer un professeur par défaut
    Professor prof = Professor.findById(1L);
    if (prof == null) {
      prof = new Professor();
      prof.setName("ProfAuto");
      prof.setLastname("System");
      prof.persist();
    }
    p.setProfessor(prof);

    // 2. Appeler le LLM pour générer la réponse JSON
    String jsonResponse = llm.generate(textePrompt);
    p.setReponseLLM(jsonResponse);
    p.setModeleLLM("JLama local (JSON)");

    try {
      //  3. Parser la réponse JSON
      JsonNode node = objectMapper.readTree(jsonResponse);

      //  4. Créer un Exercice automatiquement à partir du JSON
      var exo = new Exercice();
      exo.setTitre(node.get("titre").asText());
      exo.setDifficulte(node.get("difficulte").asText());
      exo.setEnonce(node.get("enonce").asText());
      exo.setSqueletteCode(node.get("squeletteCode").asText());
      exo.setSolutionExemple(node.get("solutionExemple").asText());
      exo.setProfessor(prof);
      exo.persist();

      p.setExercice(exo);

    } catch (Exception e) {
      Log.error(" Erreur de parsing JSON du LLM : " + e.getMessage());
      // Si parsing échoue, on garde la réponse brute
    }

    //  5. Persister le prompt
    p.persist();
    return p;
  }

  @Transactional
  public void delete(Long id) {
    Prompt.deleteById(id);
  }
}