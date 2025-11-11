package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkiverse.langchain4j.jlama.*;
import io.quarkus.logging.Log;
import fr.umlv.m1.dto.CreateExerciseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

@ApplicationScoped
public class LLMService {

    @Inject
    ChatModel chatModel; // modèle classique

    /** Demande un JSON structuré pour créer un Exercice */
    public String generateExerciseJSON(String consigne) {

        // 🧠 SYSTEM PROMPT — detailed and pedagogical version
        String systemPrompt = """
            You are a code generation model.
            You must output **only** a JSON object, with no explanations or extra text.
            All generated code must be written for **Java 23**.
            
            STRICT OUTPUT RULES:
            - The first character of your output must be '{'.
            - The last character must be '}'.
            - No text, comments, or markdown before or after.
            - All string values must use double quotes.
            - Escape inner quotes with \\\\\" and newlines with \\\\n.
            - The JSON must be strictly valid and directly parsable.
            
            JSON KEYS (exactly five):
            "title", "difficulty", "statement", "skeletonCode", "solutionExample".
            
            DETAILED REQUIREMENTS:
            1. "title" — a short and relevant title in English.
            2. "difficulty" — must be one of: L1, L2, L3, M1, M2.
            3. "statement" — must clearly explain the goal of the exercise in **English**.
            4. "skeletonCode" — must include:
               - Valid **Java 23** code (not empty),
               - At least one line containing **// TODO**, where the student must write code,
               - A minimal runnable structure (e.g., a `class` with a `main` method),
               - ⚠️ All `// TODO` comments must appear **only** inside "skeletonCode".
               - Any solution should not appear there.
            5. "solutionExample" — must contain the **complete and correct Java 23 code**:
               - It must **not contain any `// TODO` comment**,
               - It must replace every TODO section with the correct code.
            6. Both "skeletonCode" and "solutionExample" must be multi-line Java code strings escaped with \\\\n for newlines.
         
            OUTPUT NOTHING ELSE.
            
            Now generate the JSON for this user instruction:
            %s
            """.formatted(consigne);
        String resp = chatModel.chat(systemPrompt);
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