package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkiverse.langchain4j.jlama.*;
import io.quarkus.logging.Log;

@ApplicationScoped
public class LLMService {

  @Inject
  ChatModel chatModel; // fourni par quarkus-langchain4j-jlama

  /** Réponse libre (texte) */
  public String generate(String userPrompt) {
    String resp = chatModel.chat(userPrompt);
    Log.infof("LLM (free): %s", preview(resp));
    return resp == null ? "" : resp.trim();
  }

  /** Demande un JSON structuré pour créer un Exercice */
  public String generateExerciseJSON(String consigne) {
    String instruction = """
      Tu es un assistant pédagogique. À partir de la consigne suivante:
      '%s'

      Retourne UNIQUEMENT un objet JSON VALIDE (pas de texte autour), au format EXACT :
      {
        "titre": "titre court",
        "difficulte": "L1|L2|L3|M1|M2",
        "enonce": "énoncé détaillé",
        "squeletteCode": "code squelette",
        "solutionExemple": "solution correcte"
      }
      """.formatted(consigne);

    String resp = chatModel.chat(instruction);
    Log.infof("LLM (json): %s", preview(resp));
    return stripCodeFences(resp == null ? "" : resp.trim());
  }

  private static String preview(String s) {
    if (s == null) return "null";
    return s.length() > 160 ? s.substring(0,160)+"..." : s;
  }

  /** Certains modèles renvoient le JSON entre ``` ou ```json ... */
  static String stripCodeFences(String s){
    String t = s.trim();
    if (t.startsWith("```")) {
      int firstNL = t.indexOf('\n');
      if (firstNL > 0) {
        t = t.substring(firstNL + 1).trim(); // enlève "```" ou "```json"
      }
      int lastFence = t.lastIndexOf("```");
      if (lastFence >= 0) {
        t = t.substring(0, lastFence).trim();
      }
    }
    return t;
  }
}