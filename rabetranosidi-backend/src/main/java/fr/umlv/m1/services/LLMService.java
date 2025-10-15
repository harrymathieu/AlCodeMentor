package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.quarkiverse.langchain4j.jlama.*;
import io.quarkus.logging.Log;

@ApplicationScoped
public class LLMService {

  @Inject
  ChatModel jlama;  // LLM fourni automatiquement par Quarkus

  /**
   * Génère un texte à partir du prompt fourni.
   * Le LLM est exécuté localement via JLama (pas d’Internet).
   */
  public String generate(String prompt) {
    Log.info(" Appel du modèle LLM local...");

    String instruction = """
            Tu es un assistant pédagogique pour étudiants en informatique.
            Génère un exercice de programmation à partir de la consigne suivante :
            '%s'.

            Retourne UNIQUEMENT un objet JSON valide au format suivant :
            {
              "titre": "titre court de l'exercice",
              "difficulte": "L1" | "L2" | "L3" | "M1" | "M2",
              "enonce": "énoncé complet de l'exercice",
              "squeletteCode": "code de départ à donner à l'étudiant",
              "solutionExemple": "solution correcte du problème"
            }
            Ne mets aucun texte avant ni après le JSON.
            """.formatted(prompt);
    String response = jlama.chat(instruction);
    Log.info("Response generate : " + (response.length() > 150 ? response.substring(0, 150) + "..." : response));
    return response.trim();
  }
}