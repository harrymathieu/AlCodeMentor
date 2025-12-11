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

        t = stripCodeFences(t);
        int start = t.indexOf('{');
        int end   = t.lastIndexOf('}');
        if (start >= 0 && end > start) {
          return t.substring(start, end + 1).trim();
        }
        return t;
    }

    private Exercise fillExerciseFromJson(Exercise exo, JsonNode n, Professor prof) {
        exo.setProfessor(prof);
        exo.setTitle(asTextSafe(n, "title"));
        exo.setDifficulty(asTextSafe(n, "difficulty"));
        exo.setStatement(asTextSafe(n, "statement"));
        exo.setSkeletonCode(asTextSafe(n, "skeletonCode"));
        exo.setSolutionExample(asTextSafe(n, "solutionExample"));
        exo.settestUnitary(asTextSafe(n, "testUnitary"));
        exo.setvalidated(false);
        return exo;
    }



    @Transactional
    public Prompt add(String textPrompt, long professorId) {
        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String raw = llm.generateExerciseJSON(textPrompt);

            Prompt p = persistPrompt(textPrompt, raw, professorId);
            if (p != null) {
                // On a réussi à parser le JSON et créer prompt + exo
                return p;
            }

            Log.warnf(
                    "Tentative %d/%d de génération échouée (JSON invalide) pour le professeur %d",
                    attempt, maxAttempts, professorId
            );
        }

        throw new WebApplicationException(
                "Impossible de générer un exercice valide. " +
                        "Essayez de reformuler ou simplifier votre prompt.",
                502
        );
    }



    protected Prompt persistPrompt(String textPrompt, String raw, long professorId) {

        Professor prof = Professor.findById(professorId);
        if (prof == null) {
            throw new WebApplicationException("Professor not found with id " + professorId, 404);
        }

        try {
            String json = extractJsonObject(raw);
            JsonNode n = objectMapper.readTree(json);

            var prompt = new Prompt(textPrompt);
            prompt.setProfessor(prof);
            prompt.setResponseLLM(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(n));

            var exo = fillExerciseFromJson(new Exercise(), n, prof);
            exo.persist();

            prompt.setExercise(exo);
            prompt.persist();

            //Prompt.flush();

            return prompt;

        } catch (Exception e) {
            Log.error("Erreur JSON : " + e.getMessage());
            Log.warn("Le JSON est invalide : ni exercice ni prompt n’ont été sauvés.");
            return null;
        }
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
        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String raw = llm.generateExerciseJSON(newTextPrompt);

            Prompt result = updatePromptAndExercise(promptId, newTextPrompt, raw);
            if (result != null) {
                return result;
            }

            Log.warnf(
                    "Régénération %d/%d échouée (JSON invalide) pour le prompt %d",
                    attempt, maxAttempts, promptId
            );
        }

        throw new WebApplicationException(
                "Impossible de régénérer un exercice valide. " +
                        "Essayez de reformuler ou de simplifier le prompt.",
                502
        );
    }


    @Transactional
    protected Prompt updatePromptAndExercise(long promptId, String textPrompt, String raw) {

        Prompt prompt = Prompt.findById(promptId);
        if (prompt == null) {
            throw new NotFoundException("Prompt not found");
        }

        prompt.setTextPrompt(textPrompt);

        try {
            String json = extractJsonObject(raw);
            JsonNode n = objectMapper.readTree(json);

            prompt.setResponseLLM(
                    objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(n)
            );

            Exercise exo = prompt.getExercise();
            if (exo == null) {
                exo = new Exercise();
                prompt.setExercise(exo);
            }

            fillExerciseFromJson(exo, n, prompt.getProfessor());
            exo.persist();

        } catch (Exception e) {
            Log.error("Erreur JSON durant la régénération : " + e.getMessage());
            return null;
        }

        prompt.persist();
        return prompt;
    }

    /**
     * NOUVELLE MÉTHODE : Applique une correction manuelle
     */
    public Prompt requestCorrection(long promptId, String feedbackInstruction) {
        // 1. Récupération de l'existant
        Prompt prompt = Prompt.findById(promptId);
        if (prompt == null) {
            throw new NotFoundException("Prompt introuvable");
        }

        String originalUserPrompt = prompt.getTextPrompt();
        String previousBadJson = prompt.getResponseLLM();

        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            // 2. Appel au LLM avec l'historique complet
            String newRawJson = llm.refineExerciseJSON(
                    originalUserPrompt,
                    previousBadJson,
                    feedbackInstruction
            );

            // 3. Mise à jour de l'exercice (réutilisation de ta méthode updatePromptAndExercise)
            Prompt result = updatePromptAndExercise(promptId, originalUserPrompt, newRawJson);

            if (result != null) {
                Log.info("Exercice corrigé avec succès.");
                return result;
            }
            Log.warn("Echec parsing correction, nouvelle tentative...");
        }

        throw new WebApplicationException("Impossible de corriger (JSON invalide du LLM).", 502);
    }



}