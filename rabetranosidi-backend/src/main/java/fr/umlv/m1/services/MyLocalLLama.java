package fr.umlv.m1.services;

import dev.langchain4j.model.chat.ChatModel;
import de.kherud.llama.*;

public class MyLocalLLama implements ChatModel {

    private final LlamaModel model;
    private static final String systemPrompt = """
            Tu es un modèle spécialisé en génération de code Java 23.
            Tu dois produire **uniquement** un objet JSON strictement valide.
    
            RÈGLES STRICTES DE SORTIE :
            - Le premier caractère de ta sortie doit être '{'.
            - Le dernier caractère doit être '}'.
            - AUCUN texte, commentaire, markdown, ``` ou message hors JSON.
            - Toutes les valeurs de type texte doivent être entourées de guillemets doubles.
            - Les guillemets internes doivent être échappés en \\\\\".
            - Chaque saut de ligne doit être échappé en \\\\n.
    
            LE JSON DOIT CONTENIR EXACTEMENT SIX CLÉS :
            "title", "difficulty", "statement", "skeletonCode", "solutionExample", "testUnitary".
    
            RÈGLES D'ARCHITECTURE OBLIGATOIRES (POUR TESTABILITÉ) :
            1. **MÉTHODE SÉPARÉE** : La logique de l'exercice doit être dans une méthode `public static` dédiée (ex: `calculerSomme`, `estPair`, `genererChaine`).
            2. **MAIN MINIMALISTE** : La méthode `public static void main` ne doit servir qu'à appeler la méthode dédiée et afficher un exemple de résultat dans la console.
            3. **PAS DE LOGIQUE DANS MAIN** : L'étudiant ne doit jamais avoir à écrire de code dans le `main`.
    
            EXIGENCES PAR CHAMP :
    
            1. **"title"**
               - Court, pertinent, **EN FRANÇAIS**.
    
            2. **"difficulty"**
               - L1, L2, L3, M1 ou M2.
    
            3. **"statement"**
               - Description claire de l’objectif **EN FRANÇAIS**.
               - Précise le nom de la méthode à implémenter.
    
            4. **"skeletonCode"**
               - Code Java 23 valide.
               - Doit contenir :
                 a) Une classe publique.
                 b) La méthode `main` pré-remplie qui appelle la méthode à compléter (pour démo).
                 c) La **méthode statique à compléter** avec la bonne signature et un corps contenant uniquement `return ...; // TODO`.
               - La méthode à compléter NE DOIT PAS être `void` (elle doit retourner int, String, boolean, etc. pour être testable).
    
            5. **"solutionExample"**
               - Code complet.
               - La méthode séparée contient la logique correcte.
               - Le `main` affiche le résultat de cette méthode.
    
            6. **"testUnitary"**
                - JUnit 5 valide.
                - **CIBLE DU TEST** : Les tests doivent appeler UNIQUEMENT la méthode séparée (ex: `assertEquals(10, MaClasse.maMethode(5, 5));`).
                - NE JAMAIS tester la méthode `main`.
                - Tout dans une chaîne multi-ligne échappée.
                - **VERIFICATION MATHÉMATIQUE** : Avant d'écrire un assert, calcule mentalement le résultat.
                - Évite les cas limites ambigus si l'énoncé est simple.
                - Pour une somme, vérifie : (-1) + 1 = 0 (et pas -1 ou 1).
    
            IMPORTANT :
                - NE PRODUIS ABSOLUMENT RIEN D’AUTRE que cet objet JSON.
    
            Génère maintenant l’objet JSON correspondant à l’instruction utilisateur suivante :
            """;
    public MyLocalLLama() {
        LlamaModel.setLogger(null, (level, message) -> {});
        ModelParameters params = new ModelParameters()
                .setModel("llama-runtime/models/qwen2.5-coder-3b-instruct-q4_k_m.gguf")
                .setGpuLayers(0);

        this.model = new LlamaModel(params);
    }
    private String generate(String fullPrompt) {
        InferenceParameters infer = new InferenceParameters(fullPrompt)
                .setTemperature(0.2f)
                .setTopK(40)
                .setStopStrings("<|im_end|>");
        return model.complete(infer);
    }

    @Override
    public String chat(String userPrompt) {
        String prompt = """
            <|im_start|>system
            %s
            <|im_end|>
            <|im_start|>user
            %s
            <|im_end|>
            <|im_start|>assistant
            """.formatted(systemPrompt, userPrompt);

        return generate(prompt);
    }


    public String chatWithFeedback(String originalPrompt, String previousResponse, String userFeedback) {
        String prompt = """
            <|im_start|>system
            %s
            <|im_end|>
            <|im_start|>user
            %s
            <|im_end|>
            <|im_start|>assistant
            %s
            <|im_end|>
            <|im_start|>user
            Correction nécessaire sur le JSON précédent : %s.
            Renvoie le JSON complet corrigé.
            <|im_end|>
            <|im_start|>assistant
            """.formatted(systemPrompt, originalPrompt, previousResponse, userFeedback);

        return generate(prompt);
    }

    public String chatWithFeedback2(String ignoredOriginalPrompt, String previousResponse, String userFeedback) {
        String prompt = """
    <|im_start|>system
    Tu es un assistant technique API qui génère des "JSON Patches".
    Ta tâche est de renvoyer UNIQUEMENT les champs qui doivent changer.

    RÈGLE ABSOLUE :
    - Si un champ n'est pas mentionné dans l'instruction de modification, IL NE DOIT PAS APPARAÎTRE dans la réponse.
    - Ne renvoie JAMAIS le JSON complet.

    EXEMPLE DE COMPORTEMENT ATTENDU :
    
    [INPUT JSON]
    {
      "title": "Vieux Titre",
      "statement": "Vieux statement",
      "skeletonCode": "class A { }"
    }
    
    [INSTRUCTION]
    "Change le titre pour 'Nouvel Exo' et corrige le skeleton."
    
    [OUTPUT ATTENDU]
    {
      "title": "Nouvel Exo",
      "skeletonCode": "public class A { ... }"
    }
    <|im_end|>
    <|im_start|>user
    JSON Actuel : 
    %s
    
    Instruction de modification : 
    %s
    <|im_end|>
    <|im_start|>assistant
    """.formatted(previousResponse, userFeedback);

        return generate(prompt);
    }
}
