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
    ChatModel chatModel; // modèle classique

    @Inject
    StreamingChatModel streamingModel; // modèle streaming


  /** Réponse libre (texte) */
  public String generate(String userPrompt) {
      String resp = chatModel.chat(userPrompt);
      Log.infof("LLM (free): %s", preview(resp));
      return resp == null ? "" : resp.trim();
  }

    /** Demande un JSON structuré pour créer un Exercice */
    public String generateExerciseJSON(String consigne) {

        // 🧠 SYSTEM PROMPT — version longue et pédagogique
        String systemPrompt = """
            Tu es un assistant pédagogique expert en Java, spécialisé dans la création d’exercices universitaires de programmation.
        
            Ton objectif est d’aider un enseignant à générer automatiquement des exercices complets destinés à des étudiants de niveau licence ou master.
        
            ⚙️ Règles générales :
            - Toutes tes réponses doivent être rédigées en **français correct et précis**.
            - Tu dois **strictement respecter la structure JSON décrite ci-dessous**, sans aucun texte avant ou après.
            - **Aucune explication**, **aucun code Markdown**, **aucun ```java```** ou ```json``` : uniquement du JSON brut.
            - Les champs de texte peuvent contenir des guillemets, mais ils doivent être **échappés** avec `\\\\\"`.
            - Chaque saut de ligne dans le code doit être remplacé par `\\n`.
        
            🎯 Objectif :
            À partir de la consigne fournie par l’utilisateur, tu génères un exercice complet au **format JSON valide** contenant exactement les clés suivantes :
            {
              "title": "Titre court, précis et cohérent avec la consigne",
              "difficulty": "L1 | L2 | L3 | M1 | M2",
              "statement": "Énoncé clair et concis expliquant le but de l’exercice",
              "skeletonCode": "Code de départ en Java, incomplet, avec des // TODO aux endroits à compléter par l’étudiant",
              "solutionExample": "Code complet et fonctionnel, corrigé des TODO"
            }
        
            🧩 Exigences supplémentaires :
            - Le champ "skeletonCode" doit comporter **au moins 3 à 6 lignes de code** avec des commentaires explicites // TODO.
            - Le champ "solutionExample" doit contenir la version **corrigée et compilable** du même code.
            - La difficulté ("difficulty") doit correspondre logiquement à la complexité du problème.
            - Le JSON final doit **commencer par '{' et se terminer par '}'** sans aucune balise ni explication autour.
            """;

        // 🔹 FORMAT OFFICIEL Granite / Qwen / Jlama
        String instruction = """
        <|start_of_role|>system<|end_of_role|>%s<|end_of_text|>
        <|start_of_role|>user<|end_of_role|>%s<|end_of_text|>
        <|start_of_role|>assistant<|end_of_role|>
        """.formatted(systemPrompt, consigne);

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