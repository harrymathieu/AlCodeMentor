package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.logging.Log;

@ApplicationScoped
public class LLMService {

    private final ChatModel chatModel;

    public LLMService() {
        this.chatModel = new MyLocalLLama();   // utilisation locale
    }

    public String generateExerciseJSON(String consigne) {

        String resp = chatModel.chat(consigne);
        Log.infof("LLM (json): %s", preview(resp));

        return stripCodeFences(resp == null ? "" : resp.trim());
    }

    private static String preview(String s) {
        if (s == null) return "null";
        return s.length() > 160 ? s.substring(0,160)+"..." : s;
    }

    static String stripCodeFences(String s) {
        String t = s.trim();
        if (t.startsWith("```")) {
            int firstNL = t.indexOf('\n');
            if (firstNL > 0) t = t.substring(firstNL + 1).trim();
            int lastFence = t.lastIndexOf("```");
            if (lastFence >= 0) t = t.substring(0, lastFence).trim();
        }
        return t;
    }
}
