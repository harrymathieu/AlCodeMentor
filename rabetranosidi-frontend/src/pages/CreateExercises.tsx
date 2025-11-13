import { TextArea, Button, Text } from "@react-ui-org/react-ui";
import { useState } from "react";
import { addPrompt, getExercisePrompts } from "../services/PromptService";
import { useParams } from "react-router-dom";
import { Editor } from "@monaco-editor/react";
import type { Exercice } from "../types/Exercice";
import "../CSS/CreateExercises.css";

export function CreateExercises() {
  const [prompt, setPrompt] = useState("");
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const { id } = useParams(); // id du prof dans l’URL (si tu l’as mis comme ça)

  async function handleGenerate() {
    if (!prompt.trim()) return;
    setLoading(true);
    setError(null);

    try {
      const p = await addPrompt(prompt, id ? parseInt(id) : undefined);
      const exo = await getExercisePrompts(p.id);
      setExercice(exo);
    } catch (e) {
      console.error(e);
      setError("Erreur pendant la génération de l'exercice 😥");
    } finally {
      setLoading(false);
    }
  }

  const hasExercise = !!exercice;

  return (
    <div className="ce-page">
      {/* Bandeau titre */}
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

      {/* Layout 2 colonnes */}
      <main className="ce-layout">
        {/* Colonne gauche : prompt */}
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
            onChange={(e) => setPrompt((e.target as HTMLTextAreaElement).value)}
          />

          {/* Zone de statut */}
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

          {/* Boutons */}
          <div className="ce-button-row">
            <Button
              color="dark"
              label={loading ? "Génération en cours..." : "Générer l'exercice"}
              disabled={loading || !prompt.trim()}
              onClick={handleGenerate}
            />
            {hasExercise && !loading && (
              <Button
                color="light"
                label="🔄 Régénérer avec ce prompt"
                onClick={handleGenerate}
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

        {/* Colonne droite : résultat */}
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
              {/* Titre */}
              <div className="ce-field-block">
                <label className="ce-label">Titre de l’exercice</label>
                <TextArea
                  value={exercice.title ?? ""}
                  rows={2}
                  onChange={(e) =>
                    setExercice({
                      ...exercice,
                      title: (e.target as HTMLTextAreaElement).value,
                    })
                  }
                />
              </div>

              {/* Enoncé */}
              <div className="ce-field-block">
                <label className="ce-label">Énoncé</label>
                <TextArea
                  value={exercice.statement ?? ""}
                  rows={8}
                  onChange={(e) =>
                    setExercice({
                      ...exercice,
                      statement: (e.target as HTMLTextAreaElement).value,
                    })
                  }
                />
              </div>

              {/* Code : squelette + solution côte à côte */}
              <div className="ce-code-grid">
                <div className="ce-code-block">
                  <div className="ce-code-header">
                    <span className="ce-label">Code squelette</span>
                  </div>
                  <Editor
                    height="220px"
                    defaultLanguage="java"
                    value={exercice.skeletonCode ?? ""}
                    onChange={(v) =>
                      setExercice({
                        ...exercice,
                        skeletonCode: v ?? "",
                      })
                    }
                    options={{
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
                    onChange={(v) =>
                      setExercice({
                        ...exercice,
                        solutionExample: v ?? "",
                      })
                    }
                    options={{
                      minimap: { enabled: false },
                      fontSize: 13,
                    }}
                  />
                </div>
              </div>

              {/* Bouton d’enregistrement */}
              <div className="ce-save-row">
                <Button
                  color="primary"
                  label="💾 Enregistrer cet exercice"
                  onClick={() => {
                    // TODO: appel backend pour sauvegarder l’exercice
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
