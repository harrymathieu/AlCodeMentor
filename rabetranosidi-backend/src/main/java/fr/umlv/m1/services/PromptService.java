package fr.umlv.m1.services;



import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.repository.PromptRepository;
import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import fr.umlv.m1.model.Exercise;


import java.util.List;

import static fr.umlv.m1.services.LLMService.*;

@ApplicationScoped
public class PromptService {

  @Inject LLMService llm;
  @Inject ObjectMapper objectMapper;

  PromptRepository repo;

    public Exercise getExercise(Long promptId){
        Prompt p = Prompt.findById(promptId);
        return p != null ? p.getExercice() : null;
    }


    public List<Prompt> listAll() {
    return Prompt.listAll();
  }

  private static String extractJsonObject(String s) {
    if (s == null) return "";
    String t = s.trim();
    // enlève d'éventuels ``` ou ```json
    t = stripCodeFences(t);
    int start = t.indexOf('{');
    int end   = t.lastIndexOf('}');
    if (start >= 0 && end > start) {
      return t.substring(start, end + 1).trim();
    }
    return t; // au pire on renvoie tel quel
  }

  /*
  @POST
  @Transactional
  public Prompt add(String textPrompt) {
    Objects.requireNonNull(textPrompt);
    var prompt = new Prompt(textPrompt);
    Professor prof = Professor.findById(1L);
    if (prof == null) prof = Professor.findAll().firstResult();
    if (prof != null) prompt.setProfessor(prof);

    String raw = null;
    try {
      raw = llm.generateExerciseJSON(textPrompt);
      String json = extractJsonObject(raw);
      prompt.setResponseLLM(objectMapper.writerWithDefaultPrettyPrinter()
          .writeValueAsString(objectMapper.readTree(json)));
      prompt.setModeleLLM("JLama local");

      // ⚠️ Ne persiste pas l'exercice dans la même transaction
      createExerciseFromJson(json, prof, prompt);

    } catch (Exception llmErr) {
      Log.error("Appel LLM échoué: " + llmErr.getMessage(), llmErr);
    }

    Log.info(">> Persisting prompt");
    prompt.persist();
    return prompt;
  }

  @Transactional
  void createExerciseFromJson(String json, Professor prof, Prompt prompt) {
    try {
      JsonNode n = objectMapper.readTree(json);
      var exo = new Exercise();
      exo.setTitre(asTextSafe(n, "titre"));
      exo.setDifficulty(asTextSafe(n, "difficulte"));
      exo.setStatement(asTextSafe(n, "enonce"));
      exo.setSqueletteCode(asTextSafe(n, "squeletteCode"));
      exo.setSolutionExample(asTextSafe(n, "solutionExemple"));
      if (prof != null) exo.setProfessor(prof);
      Log.infof("Persisting exercise for prof=%s", prof);
      try {

        exo.persist();
      } catch (Exception e) {
        Log.error("Échec persist exercice: " + e.getClass().getSimpleName() + " - " + e.getMessage());
      }
      prompt.setExercice(exo);
    } catch (Exception e) {
      Log.error("Erreur JSON ou persistance Exo : " + e.getMessage());
    }
  }
  */
  public Prompt add(String textPrompt) {
    // 🔸 appel lent, sans transaction
    String raw = llm.generateExerciseJSON(textPrompt);

    // 🔹 puis on persiste dans une transaction fraîche
    return persistPrompt(textPrompt, raw);
  }

  @Transactional
  protected Prompt persistPrompt(String textPrompt, String raw) {
    var prompt = new Prompt(textPrompt);
    Professor prof = Professor.findById(1L);
    prompt.setProfessor(prof);

    try {
      String json = extractJsonObject(raw);
      prompt.setResponseLLM(objectMapper.writerWithDefaultPrettyPrinter()
          .writeValueAsString(objectMapper.readTree(json)));
      var n = objectMapper.readTree(json);
      var exo = new Exercise();
      exo.setTitle(asTextSafe(n,"title"));
      exo.setDifficulty(asTextSafe(n,"difficulty"));
      exo.setStatement(asTextSafe(n,"statement"));
      exo.setSkeletonCode(asTextSafe(n,"skeletonCode"));
      exo.setSolutionExample(asTextSafe(n,"solutionExample"));
      exo.setProfessor(prof);
      exo.persist();

      prompt.setTextPrompt(textPrompt);
      //prompt.setModeleLLM(llm.chatModel.toString());
      //prompt.setDateGeneration();
      prompt.setExercice(exo);
    } catch (Exception e) {
      Log.error("Erreur JSON : " + e.getMessage());
    }

    prompt.persist();
    return prompt;
  }
  private static String asTextSafe(JsonNode n, String field){
    JsonNode v = (n == null) ? null : n.get(field);
    return v != null && !v.isNull() ? v.asText() : "";
  }

  @Transactional
  public void delete(Long id) {
    Prompt.deleteById(id);
  }


}