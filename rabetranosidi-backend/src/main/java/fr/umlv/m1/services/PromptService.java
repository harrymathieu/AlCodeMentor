package fr.umlv.m1.services;



import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.PromptRepository;
import fr.umlv.m1.repository.StudentRepository;
import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import fr.umlv.m1.model.Exercise;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;


import java.util.List;

import static fr.umlv.m1.services.LLMService.*;

@ApplicationScoped
public class PromptService {

    @Inject LLMService llm;
    @Inject ObjectMapper objectMapper;

    PromptRepository repo;



    public Exercise getExercise(long promptId){
        Prompt p = Prompt.findById(promptId);
        return p != null ? p.getExercise() : null;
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


  public Prompt add(String textPrompt, long professorId) {
    // 🔸 appel lent, sans transaction
    String raw = llm.generateExerciseJSON(textPrompt);

    // 🔹 puis on persiste dans une transaction fraîche
    return persistPrompt(textPrompt, raw, professorId);
  }

    @Transactional
    protected Prompt persistPrompt(String textPrompt, String raw, long professorId) {

        Professor prof = Professor.findById(professorId);
        if (prof == null) {
            throw new WebApplicationException("Professor not found with id " + professorId, 404);
        }

        var prompt = new Prompt(textPrompt);
        prompt.setProfessor(prof);

        try {
            // Essai d’extraction JSON
            String json = extractJsonObject(raw);
            JsonNode n = objectMapper.readTree(json);

            // formate
            prompt.setResponseLLM(
                    objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(n)
            );

            // Création de l'exercice
            var exo = new Exercise();
            exo.setTitle(asTextSafe(n, "title"));
            exo.setDifficulty(asTextSafe(n, "difficulty"));
            exo.setStatement(asTextSafe(n, "statement"));
            exo.setSkeletonCode(asTextSafe(n, "skeletonCode"));
            exo.setSolutionExample(asTextSafe(n, "solutionExample"));
            exo.setProfessor(prof);
            exo.settestUnitary(asTextSafe(n, "testUnitary"));
            exo.setvalidated(false);

            exo.persist();

            prompt.setExercise(exo);

        } catch (Exception e) {
            Log.error("Erreur JSON : " + e.getMessage());
            Log.warn("Le modèle n’a pas produit un JSON valide. Le prompt n'est PAS enregistré.");

            return null;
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

    public Prompt regenerate(long promptId, String newTextPrompt) {
        // appel lent LLM hors transaction
        String raw = llm.generateExerciseJSON(newTextPrompt);
        return updatePromptAndExercise(promptId, newTextPrompt, raw);
    }

    @Transactional
    protected Prompt updatePromptAndExercise(long promptId, String textPrompt, String raw) {
        Prompt prompt = Prompt.findById(promptId);
        if (prompt == null) {
            throw new NotFoundException("Prompt not found");
        }

        Professor prof = prompt.getProfessor();
        prompt.setTextPrompt(textPrompt);
        prompt.setResponseLLM(raw);

        try {
            String json = extractJsonObject(raw);
            JsonNode n = objectMapper.readTree(json);

            Exercise exo = prompt.getExercise();
            if (exo == null) {
                exo = new Exercise();
                exo.setProfessor(prof);
                prompt.setExercise(exo);
            }

            exo.setTitle(asTextSafe(n, "title"));
            exo.setDifficulty(asTextSafe(n, "difficulty"));
            exo.setStatement(asTextSafe(n, "statement"));
            exo.setSkeletonCode(asTextSafe(n, "skeletonCode"));
            exo.setSolutionExample(asTextSafe(n, "solutionExample"));
            exo.settestUnitary(asTextSafe(n,"testUnitary"));
            exo.setvalidated(false); // on repasse en brouillon
            exo.persist();

        } catch (Exception e) {
            Log.error("Erreur JSON : " + e.getMessage());
        }

        prompt.persist();
        return prompt;
    }


}