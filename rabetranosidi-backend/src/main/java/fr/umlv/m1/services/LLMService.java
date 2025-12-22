package fr.umlv.m1.services;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.logging.Log;

@ApplicationScoped
public class LLMService {

    private final MyLocalLLama chatModel;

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


    public String refineExerciseJSON2(String consigneInitiale, String ancienJSON, String feedback) {
        Log.infof("LLM Correction demandée : %s", feedback);

        String resp = chatModel.chatWithFeedback2(consigneInitiale, ancienJSON, feedback);

        Log.infof("LLM (corrigé): %s", preview(resp));
        return stripCodeFences(resp == null ? "" : resp.trim());
    }


}
