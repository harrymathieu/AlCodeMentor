package fr.umlv.m1.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Prompt;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.ProfessorRepository;
import fr.umlv.m1.repository.PromptRepository;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

import java.util.List;

@ApplicationScoped
public class PromptService {

    @Inject LLMService llm;
    @Inject ObjectMapper objectMapper;

    // Indispensable pour que @Transactional fonctionne lors des appels internes
    @Inject PromptService self;

    @Inject PromptRepository promptRepo;
    @Inject ProfessorRepository professorRepo;

    public Exercise getExercise(long promptId){
        Prompt p = promptRepo.findById(promptId);
        return p != null ? p.getExercise() : null;
    }

    public List<Prompt> listAll() {
        return promptRepo.listAll();
    }

    // --- CORRECTION DU PARSING JSON ---
    private static String extractJsonObject(String s) {
        if (s == null || s.isBlank()) return "";

        String t = s.trim();

        // 1. On cherche d'abord un bloc de code Markdown ``` ... ```
        int fenceStart = t.indexOf("```");
        if (fenceStart != -1) {
            int fenceEnd = t.lastIndexOf("```");
            if (fenceEnd > fenceStart) {
                // On garde l'intérieur
                t = t.substring(fenceStart + 3, fenceEnd).trim();
                // Si ça commence par "json", on l'enlève
                if (t.toLowerCase().startsWith("json")) {
                    t = t.substring(4).trim();
                }
            }
        }

        // 2. Ensuite, on cherche les accolades { ... } les plus larges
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

    // Pas de @Transactional ici (LLM lent)
    public Prompt add(String textPrompt, long professorId) {
        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String raw = llm.generateExerciseJSON(textPrompt);

            // Appel via 'self' pour activer la transaction
            Prompt p = self.persistPrompt(textPrompt, raw, professorId);
            if (p != null) {
                return p;
            }

            Log.warnf("Tentative %d/%d de génération échouée (JSON invalide) pour le professeur %d", attempt, maxAttempts, professorId);
        }

        throw new WebApplicationException("Impossible de générer un exercice valide. Reformulez le prompt.", 502);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Prompt persistPrompt(String textPrompt, String raw, long professorId) {
        // Utilisation du Repo injecté
        Professor prof = professorRepo.findById(professorId);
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

            prompt.setExercise(exo);
            promptRepo.persist(prompt); // Cascade gère l'exercice

            return prompt;

        } catch (Exception e) {
            Log.error("Erreur parsing JSON : " + e.getMessage());
            // Log.debug("Raw content: " + raw); // Décommentez pour débugger
            return null;
        }
    }

    private static String asTextSafe(JsonNode n, String field){
        JsonNode v = (n == null) ? null : n.get(field);
        return v != null && !v.isNull() ? v.asText() : "";
    }

    @Transactional
    public void delete(Long id) {
        promptRepo.deleteById(id);
    }

    // Pas de @Transactional ici
    public Prompt regenerate(long promptId, String newTextPrompt) {
        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String raw = llm.generateExerciseJSON(newTextPrompt);

            Prompt result = self.updatePromptAndExercise(promptId, newTextPrompt, raw);
            if (result != null) {
                return result;
            }

            Log.warnf("Régénération %d/%d échouée", attempt, maxAttempts);
        }

        throw new WebApplicationException("Impossible de régénérer un exercice valide.", 502);
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Prompt updatePromptAndExercise(long promptId, String textPrompt, String raw) {
        Prompt prompt = promptRepo.findById(promptId);
        if (prompt == null) {
            throw new NotFoundException("Prompt not found");
        }

        prompt.setTextPrompt(textPrompt);

        try {
            String json = extractJsonObject(raw);
            JsonNode n = objectMapper.readTree(json);

            prompt.setResponseLLM(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(n));

            Exercise exo = prompt.getExercise();
            if (exo == null) {
                exo = new Exercise();
                prompt.setExercise(exo);
            }

            fillExerciseFromJson(exo, n, prompt.getProfessor());
            // Le flush JPA se fera en fin de transaction

        } catch (Exception e) {
            Log.error("Erreur JSON durant la régénération : " + e.getMessage());
            return null;
        }

        return prompt;
    }

    public Prompt requestCorrection(long promptId, String feedbackInstruction) {
        // Lecture hors transaction longue
        PromptData data = self.getPromptData(promptId);

        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            // Appel LLM
            String newRawJson = llm.refineExerciseJSON(
                    data.textPrompt,
                    data.previousJson,
                    feedbackInstruction
            );

            // Mise à jour BDD
            Prompt result = self.updatePromptAndExercise(promptId, data.textPrompt, newRawJson);

            if (result != null) {
                Log.info("Exercice corrigé avec succès.");
                return result;
            }
        }
        throw new WebApplicationException("Impossible de corriger (JSON invalide du LLM).", 502);
    }

    public Prompt requestCorrection2(long promptId, String feedbackInstruction) {
        PromptData data = self.getPromptData(promptId);

        final int maxAttempts = 3;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String newPartialJson = llm.refineExerciseJSON2(
                    null,
                    data.previousJson,
                    feedbackInstruction
            );

            Prompt result = self.applyMergeCorrection(promptId, newPartialJson);

            if (result != null) {
                Log.info("Exercice corrigé et fusionné avec succès.");
                return result;
            }
        }
        throw new WebApplicationException("Impossible de corriger après 3 essais.", 502);
    }

    // --- Helpers Transactionnels ---

    public record PromptData(String textPrompt, String previousJson) {}

    @Transactional
    public PromptData getPromptData(long promptId) {
        Prompt p = promptRepo.findById(promptId);
        if (p == null) throw new NotFoundException("Prompt introuvable");
        return new PromptData(p.getTextPrompt(), p.getResponseLLM());
    }

    @Transactional(Transactional.TxType.REQUIRES_NEW)
    public Prompt applyMergeCorrection(long promptId, String newPartialJson) {
        Prompt prompt = promptRepo.findById(promptId);
        if (prompt == null) return null;

        try {
            String cleanPartialJson = extractJsonObject(newPartialJson);
            JsonNode partialNode = objectMapper.readTree(cleanPartialJson);

            Exercise exo = prompt.getExercise();
            if (exo == null) return null;

            mergeExerciseFromJson(exo, partialNode);

            String updatedFullJson = mergeJsonString(prompt.getResponseLLM(), cleanPartialJson);
            prompt.setResponseLLM(updatedFullJson);

            return prompt;

        } catch (Exception e) {
            Log.warn("Echec parsing correction : " + e.getMessage());
            return null;
        }
    }

    private void mergeExerciseFromJson(Exercise exo, JsonNode n) {
        if (n.has("title") && !n.get("title").asText().isBlank()) exo.setTitle(n.get("title").asText());
        if (n.has("statement") && !n.get("statement").asText().isBlank()) exo.setStatement(n.get("statement").asText());
        if (n.has("difficulty") && !n.get("difficulty").asText().isBlank()) exo.setDifficulty(n.get("difficulty").asText());
        if (n.has("skeletonCode") && !n.get("skeletonCode").asText().isBlank()) exo.setSkeletonCode(n.get("skeletonCode").asText());
        if (n.has("solutionExample") && !n.get("solutionExample").asText().isBlank()) exo.setSolutionExample(n.get("solutionExample").asText());
        if (n.has("testUnitary") && !n.get("testUnitary").asText().isBlank()) exo.settestUnitary(n.get("testUnitary").asText());
    }

    private String mergeJsonString(String originalJson, String partialUpdateJson) {
        try {
            ObjectNode mainNode = (ObjectNode) objectMapper.readTree(originalJson);
            JsonNode updateNode = objectMapper.readTree(partialUpdateJson);
            updateNode.fields().forEachRemaining(entry -> mainNode.set(entry.getKey(), entry.getValue()));
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(mainNode);
        } catch (Exception e) {
            return partialUpdateJson;
        }
    }
}