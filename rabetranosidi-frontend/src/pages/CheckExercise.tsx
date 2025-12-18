import { Editor } from "@monaco-editor/react";
import { deleteExerciseById, getExerciceById, getExerciseBySubmissionId } from "../services/ExerciseService";
import { requestCorrection } from "../services/PromptService"; // Assurez-vous que l'import pointe vers le bon fichier
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import type { Exercice } from "../types/Exercice";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import type { Submission } from "../types/Submission";
import { getSubmission, getSubmissionsByExerciseId } from "../services/SubmissionService";
import { Table, Button } from "@react-ui-org/react-ui";
import type { Student } from "../types/Student";

// On importe le CSS
import "../CSS/CheckExercise.css";

export function CheckExercise({ mode }: { mode: "student" | "professor" }) {
  const { id, submissionId, studentId } = useParams();
  const navigator = useNavigate();

  // États de données
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [submissionResult, setSubmissionResult] = useState<Submission | null>(null);
  const [submissions, setSubmissions] = useState<Submission[]>([]);
  
  // États d'interface
  const [activeTab, setActiveTab] = useState<"details" | "submissions">("details");
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  // États pour la modification par IA (Correction Manuelle)
  const [correctionInstruction, setCorrectionInstruction] = useState("");
  const [isCorrecting, setIsCorrecting] = useState(false);

  useEffect(() => {
    let mounted = true;
    setLoading(true);
    setErr(null);

    async function run() {
      try {
        if (mode === "professor") {
          if (!id) throw new Error("Exercise ID manquant");
          const data = await getExerciceById(Number(id));
          if (mounted) setExercice(data);
          
          const sub = await getSubmissionsByExerciseId(data.id);
          if (mounted) setSubmissions(sub);
        } else {
          const sid = studentId ?? localStorage.getItem("studentId");
          if (!sid) throw new Error("Student ID manquant");
          if (!submissionId) throw new Error("Submission ID manquant");

          const exo = await getExerciseBySubmissionId(Number(submissionId));
          if (mounted) setExercice(exo);

          const sub = await getSubmission(Number(sid), Number(exo.id));
          if (mounted) setSubmissionResult(sub);
        }
      } catch (e: any) {
        if (mounted) setErr(e?.message ?? "Erreur inattendue");
      } finally {
        if (mounted) setLoading(false);
      }
    }

    run();
    return () => {
      mounted = false;
    };
  }, [mode, id, submissionId, studentId]);

  // --- Gestionnaire de la correction par IA ---
  const handleManualCorrection = async () => {
    if (!exercice || !correctionInstruction.trim()) return;

    setIsCorrecting(true);
    try {
      // On envoie l'ID et l'instruction au backend
      const updatedPrompt = await requestCorrection(exercice.id, correctionInstruction);
      
      // On met à jour l'exercice affiché avec les nouvelles données reçues
      // (On suppose que updatedPrompt renvoie un objet compatible avec Exercice ou Prompt)
      setExercice((prev) => prev ? { ...prev, ...updatedPrompt } : null);
      
      setCorrectionInstruction("");
      alert("✨ Exercice mis à jour avec succès par l'IA !");
    } catch (error) {
      console.error(error);
      alert("Erreur lors de la modification de l'exercice.");
    } finally {
      setIsCorrecting(false);
    }
  };

  if (loading) return <div className="loading-container"><div className="spinner"></div> Chargement...</div>;
  if (err) return <div className="error-container">Erreur: {err}</div>;
  if (!exercice) return <div className="error-container">Aucun exercice trouvé.</div>;

  return (
    <div className="check-exercise-container">
      {/* --- En-tête de navigation --- */}
      <div className="header-actions">
        <Button label="← Retour" variant="ghost" onClick={() => window.history.back()} />
        {mode === "professor" && (
            <Button 
                label="Supprimer l'exercice" 
                color="danger"
                onClick={() => {
                    if (!exercice) return;
                    if(confirm("Êtes-vous sûr de vouloir supprimer cet exercice définitivement ?")) {
                        deleteExerciseById(exercice.id).then(() => navigator(-1));
                    }
                }} 
            />
        )}
      </div>

      {/* --- Tabs --- */}
      <div className="tabs-wrapper">
        <Tabs>
          <TabsItem 
            label="Détails de l'exercice" 
            active={activeTab === "details"}
            onClick={() => setActiveTab("details")} 
          />
          <TabsItem
            label={mode === "professor" ? "Soumissions des étudiants" : "Ma soumission"}
            active={activeTab === "submissions"}
            onClick={() => setActiveTab("submissions")}
          />
        </Tabs>
      </div>

      <div className="tab-content">
        {/* ================= ONGLET DÉTAILS ================= */}
        {activeTab === "details" && (
          <div className="details-layout">
            {/* Bloc Titre et Énoncé */}
            <div className="exercise-card info-card">
              <h1 className="exercise-title">{exercice.title}</h1>
              <div className="exercise-statement">
                <strong>Énoncé :</strong>
                <p>{exercice.statement}</p>
              </div>
            </div>

            {/* --- ZONE DE MODIFICATION PAR IA (Professor Only) --- */}
            {mode === "professor" && (
                <div className="ai-modification-box">
                    <div className="ai-header">
                        <h3>🔧 Modifier cet exercice via IA</h3>
                        <span className="ai-badge">Mode Professeur</span>
                    </div>
                    <p className="ai-desc">Demandez à l'IA de réécrire l'énoncé, changer les tests ou corriger le code squelette.</p>
                    
                    <textarea
                        className="ai-textarea"
                        placeholder="Ex : Change le nom de la classe pour 'Calculator' et ajoute un test pour la division par zéro..."
                        value={correctionInstruction}
                        rows={3}
                        disabled={isCorrecting}
                        onChange={(e) => setCorrectionInstruction(e.target.value)}
                    />
                    
                    <div className="ai-actions">
                        <Button
                            color="warning"
                            label={isCorrecting ? "Génération en cours..." : "✨ Appliquer les changements"}
                            disabled={isCorrecting || !correctionInstruction.trim()}
                            onClick={handleManualCorrection}
                        />
                    </div>
                </div>
            )}

            {/* Grille des Éditeurs */}
            <div className={`editors-grid ${mode === "professor" ? "three-cols" : "one-col"}`}>
              
              {/* Code Squelette */}
              <div className="editor-card">
                <h3>🧩 Code Squelette</h3>
                <Editor
                  height="300px"  // <--- CHANGEMENT ICI (était 300px)
                  defaultLanguage="java"
                  value={exercice.skeletonCode}
                  options={{ readOnly: true, minimap: { enabled: false }, scrollBeyondLastLine: false }}
                  className="monaco-wrapper"
                />
              </div>

              {/* Solution et Tests (Vu par prof uniquement) */}
              {mode === "professor" && (
                <>
                  <div className="editor-card">
                    <h3>✅ Solution Attendue</h3>
                    <Editor
                      height="300px" // <--- CHANGEMENT ICI
                      defaultLanguage="java"
                      value={exercice.solutionExample}
                      options={{ readOnly: true, minimap: { enabled: false }, scrollBeyondLastLine: false }}
                      className="monaco-wrapper"
                    />
                  </div>
                  <div className="editor-card">
                    <h3>🧪 Tests Unitaires</h3>
                    <Editor
                      height="300px" // <--- CHANGEMENT ICI
                      defaultLanguage="java"
                      value={exercice.testUnitary}
                      options={{ readOnly: true, minimap: { enabled: false }, scrollBeyondLastLine: false }}
                      className="monaco-wrapper"
                    />
                  </div>
                </>
              )}
            </div>
          </div>
        )}

        {/* ================= ONGLET SOUMISSIONS ================= */}
        {activeTab === "submissions" && (
          <div className="submissions-layout">
            
            {/* Vue Étudiant */}
            {mode === "student" && (
              <div className="exercise-card submission-detail">
                <h2>Ma Soumission</h2>
                <div className="status-bar">
                    <span className="label">Statut :</span> 
                    <span className={`badge ${submissionResult?.status?.toLowerCase()}`}>{submissionResult?.status ?? "N/A"}</span>
                </div>
                
                {submissionResult?.feedback && (
                    <div className="feedback-section">
                        <h4>Feedback de l'IA :</h4>
                        <p>{submissionResult.feedback}</p>
                    </div>
                )}

                <h3>Mon Code :</h3>
                <Editor
                  height="400px"
                  defaultLanguage="java"
                  value={submissionResult?.codeSubmit ?? "// Aucune soumission trouvée."}
                  options={{ readOnly: true, minimap: { enabled: false } }}
                  className="monaco-wrapper"
                />
              </div>
            )}

            {/* Vue Professeur */}
            {mode === "professor" && (
              <div className="exercise-card">
                <h2>Soumissions des Étudiants</h2>
                <div className="table-container">
                    <Table
                      columns={[
                        { label: "Étudiant", name: "student", format: (s : Student | undefined) => s ? <strong>{s.firstname} {s.lastname}</strong> : <em>Inconnu</em> },
                        { label: "Date", name: "dateSubmission", format: (d: string) => new Date(d).toLocaleDateString() + " " + new Date(d).toLocaleTimeString() },
                        { label: "Statut", name: "status", format: (status: string) => <span className={`badge ${status?.toLowerCase()}`}>{status}</span> },
                        { label: "Note", name: "grade", format: (g: any) => g !== null ? <strong>{g}/20</strong> : "-" },
                        {
                          label: "Action",
                          name: "id",
                          format: (subId: number) => {
                            const row = submissions.find(s => s.id === subId);
                            return (
                              <Button
                                size="small"
                                label="Voir détails"
                                onClick={() => {
                                  if (!row) return;
                                  navigator(
                                    `/professors/${localStorage.getItem("professorId")}/exercise/${id}/submissions/${row.id}`,
                                    { state: { exercice, submission: row } }
                                  );
                                }}
                              />
                            );
                          }
                        }
                      ]}
                      rows={submissions}
                    />
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}