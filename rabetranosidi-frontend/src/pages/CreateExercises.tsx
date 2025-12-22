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
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [generated, setGenerated] = useState(false);
  const [initialPrompt, setInitialPrompt] = useState<Prompt | null>(null);
  
  const [checkResult, setCheckResult] = useState<ExecutionResult | null>(null);
  const [isSaving, setIsSaving] = useState(false);
  
  // --- États pour la Modification Ciblée (Modale / Magic Button) ---
  const [editingSection, setEditingSection] = useState<string | null>(null);
  const [modalInstruction, setModalInstruction] = useState("");

  // --- État pour la Modification Générale (Petit Chat en bas) ---
  const [manualInstruction, setManualInstruction] = useState("");

  const [isCorrecting, setIsCorrecting] = useState(false); // Loader partagé pour les corrections

  const navigator = useNavigate();
  const { id } = useParams(); 

  // --- Gestion de la Sauvegarde ---
  const handleSave = async () => {
    if (!exercice) return;
    setIsSaving(true); 
    try {
        await validate(exercice.id); 
        await new Promise(resolve => setTimeout(resolve, 200));
        alert("Exercice enregistré avec succès !");
        navigator(-1);
    } catch (error) {
        console.error(error);
        alert("Erreur lors de la validation.");
    } finally {
        setIsSaving(false);
    }
  };

  // --- Gestion de la Génération Initiale ---
  async function handleGenerate() {
    if (!prompt.trim()) return;
    setLoading(true);
    setError(null);
    setGenerated(false);

    try {
      const p = await addPrompt(prompt, id ? parseInt(id) : undefined);
      if (!p.exercise) throw new Error("Le modèle a répondu sans générer d'exercice.");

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

  // --- Gestion de la Régénération complète ---
  async function regenerateExercise() {
    if (!prompt.trim() || !initialPrompt) return;
    setLoading(true);
    setError(null);
    try {
        const p = await regenerate(initialPrompt.id, prompt);
        if (!p.exercise) throw new Error("Erreur : le LLM n'a pas fourni d'exercice.");
        setInitialPrompt(p);
        setExercice(p.exercise);
        const feedback = await checkExercise(p.exercise.id);
        setCheckResult(feedback);
    } catch (e) {
        console.error(e);
        setError("Erreur pendant la régénération.");
    } finally {
        setLoading(false);
    }
  }

  // --- Cas 1 : Modification Ciblée (Via Modale / Magic Buttons) ---
  async function handleTargetedCorrection() {
    if (!initialPrompt || !modalInstruction.trim() || !exercice) return;
    
    let finalPrompt = modalInstruction;
    
    // On ajoute le contexte [FOCUS]
    if (editingSection === "title") {
        finalPrompt = `[FOCUS: TITRE] Modifie le titre : ${modalInstruction}`;
    } else if (editingSection === "statement") {
        finalPrompt = `[FOCUS: ÉNONCÉ] Réécris l'énoncé : ${modalInstruction}`;
    } else if (editingSection === "skeleton") {
        finalPrompt = `[FOCUS: CODE SQUELETTE] Modifie le code squelette : ${modalInstruction}`;
    } else if (editingSection === "solution") {
        finalPrompt = `[FOCUS: SOLUTION] Modifie la solution : ${modalInstruction}`;
    } else if (editingSection === "tests") {
        finalPrompt = `[FOCUS: TESTS] Modifie les tests unitaires : ${modalInstruction}`;
    }

    setIsCorrecting(true);
    setEditingSection(null); // On ferme la modale
    setModalInstruction(""); // On vide la modale

    try {
      const correctedPrompt = await requestCorrection(initialPrompt.id, finalPrompt);
      if (!correctedPrompt.exercise) throw new Error("L'IA n'a pas renvoyé d'exercice corrigé.");
      setInitialPrompt(correctedPrompt);
      setExercice(correctedPrompt.exercise);
      const newFeedback = await checkExercise(correctedPrompt.exercise.id);
      setCheckResult(newFeedback);
    } catch (e) {
        console.error(e);
        alert("Erreur lors de la correction ciblée.");
    } finally {
        setIsCorrecting(false);
    }
  }

  // --- Cas 2 : Modification Générale (Petit Chat en bas) ---
  async function handleManualCorrection() {
    if (!initialPrompt || !manualInstruction.trim() || !exercice) return;
    
    setIsCorrecting(true);
    // On garde l'instruction telle quelle, c'est une modif globale
    const instruction = manualInstruction;
    setManualInstruction(""); // On vide le champ général

    try {
      const correctedPrompt = await requestCorrection(initialPrompt.id, instruction);
      if (!correctedPrompt.exercise) throw new Error("L'IA n'a pas renvoyé d'exercice corrigé.");
      setInitialPrompt(correctedPrompt);
      setExercice(correctedPrompt.exercise);
      const newFeedback = await checkExercise(correctedPrompt.exercise.id);
      setCheckResult(newFeedback);
    } catch (e) {
      console.error(e);
      alert("Erreur lors de la correction manuelle.");
    } finally {
      setIsCorrecting(false);
    }
  }

  // --- Cas 3 : Auto-Correction (Erreurs techniques) ---
  async function handleAutoCorrection() {
      if (!checkResult || !initialPrompt || !exercice) return;
      setIsCorrecting(true);
      
      let feedbackForLLM = "";
      if (!checkResult.compiled) {
          feedbackForLLM = `[FOCUS: CORRECTION TECHNIQUE] Le code ne compile pas. Erreurs :\n${checkResult.compilationOutput}`;
      } else if (!checkResult.testsPassed) {
          feedbackForLLM = `[FOCUS: CORRECTION TECHNIQUE] Le code compile mais les tests échouent. Erreurs :\n${checkResult.testFailures.join("\n")}`;
      }

      try {
          const correctedPrompt = await requestCorrection(initialPrompt.id, feedbackForLLM);
          if (!correctedPrompt.exercise) throw new Error("Correction vide");
          setInitialPrompt(correctedPrompt);
          setExercice(correctedPrompt.exercise);
          const newFeedback = await checkExercise(correctedPrompt.exercise.id);
          setCheckResult(newFeedback);
      } catch (e) {
          console.error(e);
          alert("L'auto-correction a échoué.");
      } finally {
          setIsCorrecting(false);
      }
  }

  // Composant Bouton Magique
  const MagicButton = ({ section }: { section: string }) => (
    <Button
        variant="ghost"       // Fond transparent, bordure subtile ou nulle
        color="warning"       // Jaune/Orange pour le côté "Magique/IA"
        size="small"          // Taille compacte pour aller dans les headers
        label="🪄 Modifier"   // Texte avec l'emoji
        onClick={() => setEditingSection(section)}
        disabled={isCorrecting} // On désactive pendant le chargement
        title={`Modifier ${section} avec l'IA`}
        // Si tu veux garder un style spécifique (hover glow), tu peux garder className
        // Mais c'est optionnel si le style par défaut te plaît.
        className="magic-btn-ui" 
    />
  );

  const hasExercise = !!exercice;

  return (
    <div className="ce-page">
      {/* --- Loader Global (Overlay) --- */}
      {isCorrecting && (
          <div className="global-loader-overlay">
              <div className="spinner"></div>
              <p>L'IA applique vos modifications...</p>
          </div>
      )}

      <header className="ce-hero">
        <div>
          <h1 className="ce-title">Studio d’exercices LLM</h1>
          <p className="ce-subtitle">
            Générez, testez et affinez vos exercices avec l'assistant IA.
          </p>
        </div>
        {id && <div className="ce-prof-tag"><span>Professeur n°{id}</span></div>}
      </header>

      <main className="ce-layout">
        {/* === GAUCHE : PROMPT === */}
        <section className="ce-panel ce-panel--prompt">
          <div className="ce-panel-header">
            <h2>Prompt</h2>
            <span className="ce-chip">Étape 1</span>
          </div>

          <TextArea
            size="large"
            placeholder="Ex : Génère un exercice Java sur les boucles..."
            value={prompt}
            rows={10}
            onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setPrompt(e.target.value)}
          />

          <div className="ce-status-row">
            {loading && <Text className="ce-status ce-status--loading">⏳ Génération en cours...</Text>}
            {error && <Text className="ce-status ce-status--error">{error}</Text>}
          </div>

          <div className="ce-button-row">
            {!generated ? (
              <Button color="dark" label={loading ? "..." : "Générer l'exercice"} disabled={loading || !prompt.trim()} onClick={handleGenerate} />
            ) : (
              <Button color="light" label="🔄 Régénérer tout" disabled={loading} onClick={regenerateExercise} />
            )}
            {prompt && (
              <Button color="light" label="Retour" onClick={() => {
                  if(initialPrompt) deletePrompt(initialPrompt.id).catch(console.error);
                  navigator(-1);
              }} />
            )}
          </div>
        </section>

        {/* === DROITE : RESULTAT === */}
        <section className="ce-panel ce-panel--result">
          <div className="ce-panel-header">
            <h2>Exercice généré</h2>
            <span className="ce-chip ce-chip--secondary">Étape 2</span>
          </div>

          {!hasExercise && !loading && (
            <div className="ce-empty-state">
              <p className="ce-empty-text">L'exercice apparaîtra ici.</p>
            </div>
          )}

          {hasExercise && exercice && (
            <div className="ce-result">
              
              {/* Titre */}
              <div className="ce-field-block">
                <div className="ce-label-row">
                    <label className="ce-label">Titre</label>
                    <MagicButton section="title" />
                </div>
                <TextArea value={exercice.title ?? ""} rows={1} readOnly />
              </div>

              {/* Énoncé */}
              <div className="ce-field-block">
                <div className="ce-label-row">
                    <label className="ce-label">Énoncé</label>
                    <MagicButton section="statement" />
                </div>
                <TextArea value={exercice.statement ?? ""} rows={6} readOnly />
              </div>

              {/* Code Grid */}
              <div className="ce-code-grid">
                <div className="ce-code-block">
                  <div className="ce-code-header">
                    <span className="ce-label">Code squelette</span>
                    <MagicButton section="skeleton" />
                  </div>
                  <Editor
                    height="250px"
                    defaultLanguage="java"
                    value={exercice.skeletonCode ?? ""}
                    options={{ readOnly: true, minimap: { enabled: false }, fontSize: 13 }}
                  />
                </div>

                <div className="ce-code-block">
                  <div className="ce-code-header">
                    <span className="ce-label">Solution attendue</span>
                    <MagicButton section="solution" />
                  </div>
                  <Editor
                    height="250px"
                    defaultLanguage="java"
                    value={exercice.solutionExample ?? ""}
                    options={{ readOnly: true, minimap: { enabled: false }, fontSize: 13 }}
                  />
                </div>
              </div>

              {/* Tests */}
              <div className="ce-field-block">
                <div className="ce-label-row">
                    <label className="ce-label">Tests unitaires</label>
                    <MagicButton section="tests" />
                </div>
                <Editor
                  height="250px"
                  defaultLanguage="java"
                  value={exercice.testUnitary ?? ""}
                  options={{ readOnly: true, minimap: { enabled: false }, fontSize: 13 }}
                />
              </div>

              {/* --- FEEDBACK BOX --- */}
              {checkResult && (
                <div className={`feedback-box ${checkResult.compiled && checkResult.testsPassed ? 'success' : 'failure'}`}>
                  <h3 className="feedback-title">
                    {checkResult.compiled && checkResult.testsPassed ? "✅ Code Valide" : "⚠️ Problème Détecté"}
                  </h3>

                  {!checkResult.compiled && (
                    <div className="error-section">
                      <strong>❌ Compilation :</strong>
                      <pre className="compilation-output">{checkResult.compilationOutput}</pre>
                    </div>
                  )}

                  {checkResult.compiled && !checkResult.testsPassed && (
                      <div className="error-section">
                          <strong>❌ Tests échoués :</strong>
                          <ul className="test-failure-list">
                            {(checkResult.testFailures || []).map((fail, i) => (
                                <li key={i} className="test-failure-item">{fail}</li>
                            ))}
                          </ul>
                      </div>
                  )}

                  {(!checkResult.compiled || !checkResult.testsPassed) && (
                    <div className="auto-correction-wrapper">
                      <Button 
                        color="warning" 
                        label={isCorrecting ? "Correction..." : "🪄 Corriger automatiquement les erreurs"}
                        disabled={isCorrecting}
                        onClick={handleAutoCorrection}
                      />
                    </div>
                  )}

                  {/* --- ZONE DE CORRECTION GÉNÉRALE (LE PETIT CHAT RESTAURÉ) --- */}
                  <div className="manual-correction-box">
                    <h3 className="manual-correction-title">
                      🔧 Modification Générale
                    </h3>
                    <p style={{ fontSize: "0.85rem", color: "#64748b", margin: "0 0 8px 0" }}>
                        Utilisez cette zone pour des changements globaux (ex: "Traduis tout en anglais"). 
                        Pour des changements précis, utilisez les boutons 🪄 ci-dessus.
                    </p>
                    <TextArea
                      placeholder="Ex : Augmente la difficulté, change le thème..."
                      value={manualInstruction}
                      rows={2}
                      onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setManualInstruction(e.target.value)}
                      disabled={isCorrecting}
                    />
                    <div className="manual-correction-actions">
                      <Button
                        color="warning"
                        label={isCorrecting ? "..." : "✨ Appliquer"}
                        disabled={isCorrecting || !manualInstruction.trim()}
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
                      disabled={isSaving || isCorrecting} 
                      onClick={handleSave}
                  />
              </div>
            </div>
          )}
        </section>
      </main>

      {/* --- MODALE DE MODIFICATION CIBLÉE (Overlay) --- */}
      {editingSection && (
          <div className="modal-overlay">
              <div className="modal-content">
                  <div className="modal-header">
                    <h3>🪄 Modification : {editingSection.toUpperCase()}</h3>
                    <button className="close-btn" onClick={() => setEditingSection(null)}>×</button>
                  </div>
                  
                  <p className="modal-desc">
                      Instruction spécifique pour <strong>{editingSection}</strong>.
                  </p>
                  
                  <textarea 
                      className="modal-textarea"
                      autoFocus
                      value={modalInstruction}
                      onChange={(e) => setModalInstruction(e.target.value)}
                      placeholder="Ex : Ajoute un cas limite, change le nom..."
                      rows={4}
                  />
                  
                  <div className="modal-actions">
                      <Button label="Annuler" variant="ghost" onClick={() => setEditingSection(null)} />
                      <Button 
                        label="✨ Appliquer" 
                        onClick={handleTargetedCorrection} 
                        disabled={!modalInstruction.trim()}
                      />
                  </div>
              </div>
          </div>
      )}

    </div>
  );
}