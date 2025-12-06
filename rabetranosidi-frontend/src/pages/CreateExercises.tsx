import { TextArea, Button, Text } from "@react-ui-org/react-ui";
import { useState } from "react";
import { addPrompt, checkExercise, regenerate } from "../services/PromptService";
import { useNavigate, useParams } from "react-router-dom";
import { Editor } from "@monaco-editor/react";
import type { Exercice } from "../types/Exercice";
import "../CSS/CreateExercises.css";
import type { Prompt } from "../types/Prompt";
import { validate } from "../services/ExerciseService";

export function CreateExercises() {
  const [prompt, setPrompt] = useState("");
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [generated, setGenerated] = useState(false);
  const [initialPrompt, setInitialPrompt] = useState<Prompt | null>(null);
  const navigator = useNavigate();

  const { id } = useParams(); 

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

      /* const feedback = await checkExercise(p.id);
      var testFailures = feedback.testsFailures;
      console.log("Test failed : " + testFailures);
      console.log(feedback.compilationOutput);
      if(!feedback.compiled){
        throw new Error("Don't compiled");
      } */

      setInitialPrompt(p);
      setExercice(p.exercise);
      setGenerated(true);

    } catch (e) {
      console.error(e);
      setError("Erreur pendant la génération de l'exercice 😥");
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

             
              <div className="ce-save-row">
                <Button
                  color="primary"
                  label="💾 Enregistrer cet exercice"
                  onClick={() => {
                    validate(exercice.id).then(() => {alert("Exercice enregistré avec succès !");});
                    navigator(-1);
                  }}
                />
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
}
