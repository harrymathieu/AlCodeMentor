package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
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
      Tu es un assistant pédagogique expert en Java.
      
      À partir de la consigne suivante :
      "%s"
      
      Génère un exercice complet **au format JSON strictement valide**.
      
      🚫 Aucune explication, aucun texte, aucun code Markdown (pas de ```java```).
      ✅ Réponds UNIQUEMENT avec le JSON, commençant par '{' et finissant par '}'.
      
      Le JSON doit contenir exactement ces clés :
      {
        "title": "Titre court et pertinent en lien avec la consigne",
        "difficulty": "L1 | L2 | L3 | M1 | M2",
        "statement": "Énoncé clair expliquant l’objectif de l’exercice",
        "skeletonCode": "Code de départ minimal, incomplet et à compléter par l’étudiant",
        "solutionExample": "Code complet et correct qui résout l’exercice"
      }
      
      ⚠️ Le code doit être encadré entre guillemets ("...") et les retours à la ligne remplacés par \\n.
      ⚠️ Tous les guillemets internes doivent être échappés : \\\".
      
      Réponds uniquement avec un JSON valide.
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