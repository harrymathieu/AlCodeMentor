import { TextArea, Button, Text } from "@react-ui-org/react-ui";
import { useState } from "react";
import { addPrompt, checkExercise, deletePrompt, regenerate, requestCorrection } from "../services/PromptService";
import { useNavigate, useParams } from "react-router-dom";
import { Editor } from "@monaco-editor/react";
import type { Exercice } from "../types/Exercice";
import "../CSS/CreateExercises.css";
import type { Prompt } from "../types/Prompt";
import { validate } from "../services/ExerciseService";
import type { ExecutionResult } from "../types/ExecutionResult";



export function CreateExercises() {
  const [prompt, setPrompt] = useState("");
  const [correctionInstruction, setCorrectionInstruction] = useState("");
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [generated, setGenerated] = useState(false);
  const [initialPrompt, setInitialPrompt] = useState<Prompt | null>(null);
  const navigator = useNavigate();

  const [checkResult, setCheckResult] = useState<ExecutionResult | null>(null);

  const [isSaving, setIsSaving] = useState(false);

  const { id } = useParams(); 


const handleSave = async () => {
    if (!exercice) return;

    setIsSaving(true); // 1. On bloque le bouton (UX)

    try {
        // 2. On attend VRAIMENT la réponse du serveur
        await validate(exercice.id); 

        // 3. Petit délai de sécurité (200ms)
        // C'est l'astuce qui règle le problème d'affichage au retour.
        // Ça laisse le temps à la base de données de finir son travail avant que
        // la page d'accueil ne recharge la liste.
        await new Promise(resolve => setTimeout(resolve, 200));

        alert("Exercice enregistré avec succès !");
        
        // 4. Maintenant on redirige
        navigator(-1);

    } catch (error) {
        console.error(error);
        alert("Erreur lors de la validation.");
    } finally {
        setIsSaving(false);
    }
};

  async function handleManualCorrection() {
    // Vérifications de sécurité
    if (!initialPrompt || !correctionInstruction.trim()) return;
    
    setLoading(true);
    setError(null);

    try {
      // 1. Appel au backend (exactement comme le Swagger)
      const correctedPrompt = await requestCorrection(initialPrompt.id, correctionInstruction);

      if (!correctedPrompt.exercise) {
        throw new Error("L'IA n'a pas renvoyé d'exercice corrigé.");
      }

      // 2. Mise à jour de l'affichage avec le nouveau résultat
      setInitialPrompt(correctedPrompt);
      setExercice(correctedPrompt.exercise);
      setCorrectionInstruction(""); // On vide le champ après l'envoi

      // 3. On relance automatiquement le "Check" (Compilation/Test) sur le nouveau code
      const newFeedback = await checkExercise(correctedPrompt.exercise.id);
      setCheckResult(newFeedback);

    } catch (e) {
      console.error(e);
      setError("Erreur lors de la correction manuelle.");
    } finally {
      setLoading(false);
    }
  }

  async function handleGenerate() {
    if (!prompt.trim()) return;
    setLoading(true);
    setError(null);
    setGenerated(false);

    try {
      const p = await addPrompt(prompt, id ? parseInt(id) : undefined);

      if (!p.exercise) {
      throw new Error("Le modèle a répondu sans générer d'exercice.");
      }

      setInitialPrompt(p);
      setExercice(p.exercise);
      setGenerated(true);

      const feedback = await checkExercise(p.exercise.id); 
      
      setCheckResult(feedback);

    } catch (e) {
      console.error(e);
      setError("Erreur pendant la génération de l'exercice 😥");
    } finally {
      setLoading(false);
    }
  }


  async function handleAutoCorrection() {
      if (!checkResult || !initialPrompt || !exercice) return;
      
      setLoading(true);
      
      let feedbackForLLM = "";
      if (!checkResult.compiled) {
          feedbackForLLM = `Le code ne compile pas. Erreurs :\n${checkResult.compilationOutput}`;
      } else if (!checkResult.testsPassed) {
          feedbackForLLM = `Le code compile mais les tests échouent :\n${checkResult.testFailures.join("\n")}`;
      }

      try {
          // On appelle le endpoint de correction (sur l'ID du Prompt cette fois)
          const correctedPrompt = await requestCorrection(initialPrompt.id, feedbackForLLM);
          
          if (!correctedPrompt.exercise) throw new Error("Correction vide");

          // Mise à jour de l'affichage avec le nouveau code
          setInitialPrompt(correctedPrompt);
          setExercice(correctedPrompt.exercise);
          
          // On relance une vérification automatique sur le nouveau code
          const newFeedback = await checkExercise(correctedPrompt.exercise.id);
          setCheckResult(newFeedback);
          
      } catch (e) {
          console.error(e);
          setError("L'auto-correction a échoué.");
      } finally {
          setLoading(false);
      }
  }

  async function regenerateExercise() {
  if (!prompt.trim() || !initialPrompt) return;
  setLoading(true);
  setError(null);

  try {
    const p = await regenerate(initialPrompt.id, prompt);

    if (!p.exercise) {
      throw new Error("Erreur : le LLM n'a pas fourni d'exercice.");
    }

    setInitialPrompt(p);
    setExercice(p.exercise);
  } catch (e) {
    console.error(e);
    setError("Erreur pendant la régénération de l'exercice 😥");
  } finally {
    setLoading(false);
  }
}

  const hasExercise = !!exercice;

  return (
    <div className="ce-page">
      <header className="ce-hero">
        <div>
          <h1 className="ce-title">Studio d’exercices LLM</h1>
          <p className="ce-subtitle">
            Écrivez un prompt, laissez le modèle générer un exercice, puis ajustez le titre,
            l’énoncé et le code avant d’enregistrer.
          </p>
        </div>
        {id && (
          <div className="ce-prof-tag">
            <span>Professeur n°{id}</span>
          </div>
        )}
      </header>

      <main className="ce-layout">
        <section className="ce-panel ce-panel--prompt">
          <div className="ce-panel-header">
            <h2>Prompt</h2>
            <span className="ce-chip">Étape 1</span>
          </div>

          <TextArea
            size="large"
            placeholder="Ex : Génère un exercice Java pour des L2 sur les boucles for et les tableaux…"
            label="Décrivez l’exercice à générer"
            value={prompt}
            rows={10}
            onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setPrompt(e.target.value)}
          />

          <div className="ce-status-row">
            {loading && (
              <Text className="ce-status ce-status--loading">
                ⏳ Le LLM réfléchit… (ça peut prendre quelques secondes)
              </Text>
            )}
            {error && (
              <Text className="ce-status ce-status--error">
                {error}
              </Text>
            )}
            {!loading && !error && hasExercise && (
              <Text className="ce-status ce-status--ok">
                Exercice généré, vous pouvez le modifier.
              </Text>
            )}
          </div>

          <div className="ce-button-row">
            {!generated ? (
              <Button
                color="dark"
                label={loading ? "Génération en cours..." : "Générer l'exercice"}
                disabled={loading || !prompt.trim()}
                onClick={handleGenerate}
              />
            ) : (
              <Button
                color="light"
                label="🔄 Régénérer avec ce prompt"
                disabled={loading}
                onClick={regenerateExercise}
              />
            )}

            {prompt && (
              <Button
                color="light"
                label="Effacer le prompt"
                onClick={() => {
                  setPrompt("");
                  setError(null);
                }}
              />
            )}

            {prompt && (
              <Button
                color="light"
                label="Retour"
                onClick={() => {
                  setPrompt("");
                  setError(null);
                  deletePrompt(initialPrompt ? initialPrompt.id : 0).catch((err) => {console.error("Erreur lors de la suppression du prompt :", err);});
                  navigator(-1);
                }}
              />
            )}
          </div>

        </section>

        
        <section className="ce-panel ce-panel--result">
          <div className="ce-panel-header">
            <h2>Exercice généré</h2>
            <span className="ce-chip ce-chip--secondary">Étape 2</span>
          </div>

          {!hasExercise && !loading && (
            <div className="ce-empty-state">
              <p className="ce-empty-title">Aucun exercice généré pour l’instant</p>
              <p className="ce-empty-text">
                Écrivez un prompt à gauche puis cliquez sur <strong>“Générer l'exercice”</strong>.
                Le titre, l’énoncé, le squelette et une solution proposée apparaîtront ici.
              </p>
            </div>
          )}

          {hasExercise && exercice && (
            <div className="ce-result">
              <div className="ce-field-block">
                <label className="ce-label">Titre de l’exercice</label>
                <TextArea
                  value={exercice.title ?? ""}
                  rows={2}
                />
              </div>

              <div className="ce-field-block">
                <label className="ce-label">Énoncé</label>
                <TextArea
                  value={exercice.statement ?? ""}
                  rows={8}
                />
              </div>

              <div className="ce-code-grid">
                <div className="ce-code-block">
                  <div className="ce-code-header">
                    <span className="ce-label">Code squelette</span>
                  </div>
                  <Editor
                    height="220px"
                    defaultLanguage="java"
                    value={exercice.skeletonCode ?? ""}
                    options={{
                      readOnly: true,
                      minimap: { enabled: false },
                      fontSize: 13,
                    }}
                  />
                </div>

                <div className="ce-code-block">
                  <div className="ce-code-header">
                    <span className="ce-label">Solution attendue</span>
                  </div>
                  <Editor
                    height="220px"
                    defaultLanguage="java"
                    value={exercice.solutionExample ?? ""}
                    options={{
                      readOnly: true,
                      minimap: { enabled: false },
                      fontSize: 13,
                    }}
                  />
                </div>
              </div>

              <div className="ce-field-block">
                <label className="ce-label">Tests unitaires</label>
                <Editor
                  height="200px"
                  defaultLanguage="java"
                  value={exercice.testUnitary ?? ""}
                  options={{
                    readOnly: true,
                    minimap: { enabled: false },
                    fontSize: 13,
                  }}
                />
              </div>

             {/* --- Bloc de Feedback Technique --- */}
              {checkResult && (
                <div className={`feedback-box ${checkResult.compiled && checkResult.testsPassed ? 'success' : 'failure'}`}>
                  
                  <h3 className="feedback-title">
                    {checkResult.compiled && checkResult.testsPassed 
                      ? "✅ Code Valide et Testé" 
                      : "⚠️ Problème Détecté"}
                  </h3>

                  {/* Cas 1 : Erreur de Compilation */}
                  {!checkResult.compiled && (
                    <div className="error-section">
                      <strong>❌ Le code ne compile pas :</strong>
                      <pre className="compilation-output">
                        {checkResult.compilationOutput}
                      </pre>
                    </div>
                  )}

                  {/* Cas 2 : Compilation OK mais Tests KO */}
                  {checkResult.compiled && !checkResult.testsPassed && (
                      <div className="error-section">
                          <strong>❌ Les tests ont échoué :</strong>
                          <ul className="test-failure-list">
                            {/* Affichage sécurisé des erreurs */}
                            {(checkResult.testFailures || []).length > 0 ? (
                                (checkResult.testFailures || []).map((fail, i) => (
                                    <li key={i} className="test-failure-item">
                                        {fail}
                                    </li>
                                ))
                            ) : (
                                /* Cas critique : Pas de détails d'erreur */
                                <li className="critical-error-item">
                                    Aucun test n'a pu être exécuté.<br/>
                                    👉 Vérifiez que le nom de la classe dans "Tests unitaires" correspond bien à la "Solution attendue".<br/>
                                    👉 Vérifiez les imports (org.junit.jupiter.api...).
                                </li>
                            )}
                          </ul>
                      </div>
                  )}

                  {/* Bouton de Correction Automatique */}
                  {(!checkResult.compiled || !checkResult.testsPassed) && (
                    <div className="auto-correction-wrapper">
                      <Button 
                        color="warning" 
                        label={loading ? "Correction en cours..." : "🪄 Demander à l'IA de corriger"}
                        disabled={loading}
                        onClick={handleAutoCorrection}
                      />
                    </div>
                  )}

                  {/* Zone de Correction Manuelle */}
                  <div className="manual-correction-box">
                    <h3 className="manual-correction-title">
                      🔧 Demander une modification précise
                    </h3>
                    <TextArea
                      placeholder="Ex : Change le nom de la classe pour 'Calculator'..."
                      value={correctionInstruction}
                      rows={2}
                      onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setCorrectionInstruction(e.target.value)}
                      disabled={loading}
                    />
                    <div className="manual-correction-actions">
                      <Button
                        color="warning"
                        label={loading ? "..." : "✨ Appliquer"}
                        disabled={loading || !correctionInstruction.trim()}
                        onClick={handleManualCorrection}
                      />
                    </div>
                  </div>
                </div>
              )}
             
              <div className="ce-save-row">
                  <Button
                      color="primary"
                      label={isSaving ? "Enregistrement..." : "💾 Enregistrer cet exercice"}
                      disabled={isSaving} 
                      onClick={handleSave}
                  />
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
