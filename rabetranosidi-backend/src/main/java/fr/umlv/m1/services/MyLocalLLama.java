package fr.umlv.m1.services;

import de.kherud.llama.args.GpuSplitMode;
import de.kherud.llama.args.LogFormat;
import dev.langchain4j.model.chat.ChatModel;
import de.kherud.llama.*;

import java.io.File;
import java.nio.file.Paths;
import java.util.function.BiConsumer;

public class MyLocalLLama implements ChatModel {

    private final LlamaModel model;
    private static final String systemPrompt = """
            Tu es un modèle spécialisé en génération de code Java 23.
            Tu dois produire **uniquement** un objet JSON strictement valide, sans aucun texte en dehors du JSON.
            
            RÈGLES STRICTES DE SORTIE :
            - Le premier caractère de ta sortie doit être '{'.
            - Le dernier caractère doit être '}'.
            - AUCUN texte, commentaire, markdown, ``` ou message hors JSON.
            - Toutes les valeurs de type texte doivent être entourées de guillemets doubles.
            - Les guillemets internes doivent être échappés en \\\\\".
            - Chaque saut de ligne doit être échappé en \\\\n.
            
            LE JSON DOIT CONTENIR EXACTEMENT SIX CLÉS :
            "title", "difficulty", "statement", "skeletonCode", "solutionExample", "testUnitary".
           
            
            EXIGENCES :
            
            1. **"title"**
               - Court, pertinent, en Francais.
            
            2. **"difficulty"**
               - L1, L2, L3, M1 ou M2.
               - Le niveau doit correspondre à la complexité réelle de l'exercice.
            
            3. **"statement"**
               - Description claire et simple de l’objectif de l’exercice (en Francais).
            
            4. **"skeletonCode"**
               - Code **Java 23 valide** EN CHAÎNE DE CARACTÈRES.
               - AUCUNE SOLUTION COMPLETE DANS  LE "skeletonCode".
               - Contient AU MOINS un `// TODO` à completer .
               - Doit contenir une classe et au moins une méthode.
               - COMPATIBILITÉ STRICTE : Doit avoir **EXACTEMENT** la même signature que "solutionExample" (Même nom de classe, même nom de méthode, mêmes types de paramètres, même type de retour).
               - Seul le corps de la méthode doit être vidé et remplacé par `// TODO`.
               - Doit être une chaîne Java valide.
               - PAS DE VOID : La méthode doit retourner une valeur testable.
            
            5. **"solutionExample"**
               - Version CORRECTE et COMPLÈTE du code.
               - AUCUN `// TODO`.
               - Entièrement fonctionnel.
            
            6. **"testUnitary"**
                - Doit contenir du **JUnit 5 valide** et  les import nécéssaire:
                   - Tests utilisant assertEquals, assertThrows, etc.
                   - Structure correcte : une classe publique + méthodes annotées @Test.
                   - Doit tester le retour de la méthode avec `assertEquals` (pas de tests sur la console).
                - Les tests doivent vérifier le comportement de la solutionExample.
                - Tout doit être dans une chaîne multi-ligne échappée en \\\\n.
                - PAS DE MAIN : Ne teste pas 'public static void main'.
  
            IMPORTANT :
                - NE PRODUIS ABSOLUMENT RIEN D’AUTRE que cet objet JSON.
                - Pas de markdown, pas de ```json, pas de texte avant/après.
            
            Génère maintenant l’objet JSON correspondant à l’instruction utilisateur suivante :
            """;

    public MyLocalLLama() {
        // ==================================================================================
        // 1. FORCER LE CHARGEMENT DE TA LIBRAIRIE CUDA (libjllama.so)
        // ==================================================================================
        try {
            // On cherche libjllama.so (avec le 'j' !)
            // On vérifie deux endroits pour être sûr (racine vs backend)
            File libFileBackend = new File("rabetranosidi-backend/native-libs/libjllama.so");
            File libFileRoot = new File("native-libs/libjllama.so");

            String pathToLoad = null;
            if (libFileBackend.exists()) {
                pathToLoad = libFileBackend.getAbsolutePath();
            } else if (libFileRoot.exists()) {
                pathToLoad = libFileRoot.getAbsolutePath();
            }

            if (pathToLoad != null) {
                System.out.println("🚀 [GPU SETUP] Librairie native trouvée : " + pathToLoad);

                // C'est LA ligne magique pour java-llama.cpp :
                // On donne le DOSSIER parent à la librairie. Elle cherchera 'libjllama.so' dedans toute seule.
                String folderPath = new File(pathToLoad).getParent();
                System.setProperty("de.kherud.llama.lib.path", folderPath);

                // On met à jour le path Java aussi par sécurité
                System.setProperty("java.library.path", folderPath);
            } else {
                System.out.println("🐢 [CPU MODE] 'libjllama.so' introuvable. Utilisation du CPU par défaut.");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Erreur setup path : " + e.getMessage());
        }

        // ==================================================================================
        // 2. LOGGER
        // ==================================================================================
        BiConsumer<LogLevel, String> loggerCallback = (level, message) -> {
            // On filtre pour voir surtout les infos GPU/CUDA
            if (level == LogLevel.WARN || level == LogLevel.ERROR || message.contains("CUDA") || message.contains("GPU")) {
                System.out.println("LLAMA [" + level + "]: " + message);
            }
        };
        LlamaModel.setLogger(LogFormat.TEXT, loggerCallback);

        // ==================================================================================
        // 3. PARAMÈTRES MODÈLE
        // ==================================================================================
        ModelParameters params = new ModelParameters()
                .setModel("llama-runtime/models/qwen2.5-coder-3b-instruct-q4_k_m.gguf")
                .setCtxSize(2048)
                .setGpuLayers(27) // 43 couches = Tout le modèle Qwen 3B sur le GPU
                .setParallel(2)
                .setBatchSize(256);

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
