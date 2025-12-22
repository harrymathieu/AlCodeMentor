import { Editor } from "@monaco-editor/react";
import { deleteExerciseById, getExerciceById, getExerciseBySubmissionId } from "../services/ExerciseService";
import { requestCorrection } from "../services/PromptService";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import type { Exercice } from "../types/Exercice";
import { Tabs, TabsItem, Table, Button } from "@react-ui-org/react-ui";
import type { Submission } from "../types/Submission";
import { getSubmission, getSubmissionsByExerciseId } from "../services/SubmissionService";
import type { Student } from "../types/Student";

import "../CSS/CheckExercise.css";

export function CheckExercise({ mode }: { mode: "student" | "professor" }) {
  const { id, submissionId, studentId } = useParams();
  const navigator = useNavigate();

  // --- États de données ---
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [submissionResult, setSubmissionResult] = useState<Submission | null>(null);
  const [submissions, setSubmissions] = useState<Submission[]>([]);
  
  // --- États d'interface ---
  const [activeTab, setActiveTab] = useState<"details" | "submissions">("details");
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  // --- États pour la modification Ciblée par IA ---
  // 'skeleton' | 'solution' | 'tests' | null
  const [editingSection, setEditingSection] = useState<string | null>(null); 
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

  // --- Gestionnaire de la correction CIBLÉE ---
  const handleTargetedCorrection = async () => {
    if (!exercice || !correctionInstruction.trim()) return;

    // Construction du prompt intelligent
    let finalPrompt = correctionInstruction;
    
    // On ajoute le contexte [FOCUS] pour guider l'IA
    if (editingSection === "skeleton") {
        finalPrompt = `[FOCUS: CODE SQUELETTE] Modifie principalement le code squelette selon cette instruction (adapte le reste uniquement si nécessaire pour la compilation) : ${correctionInstruction}`;
    } else if (editingSection === "solution") {
        finalPrompt = `[FOCUS: SOLUTION] Modifie principalement la solution selon cette instruction : ${correctionInstruction}`;
    } else if (editingSection === "tests") {
        finalPrompt = `[FOCUS: TESTS] Modifie principalement les tests unitaires selon cette instruction : ${correctionInstruction}`;
    }

    setIsCorrecting(true);
    // On ferme la modale immédiatement pour l'UX, le loader se gère globalement ou via un toast idéalement
    // Ici on garde la modale ouverte ou on la ferme, au choix. Fermons-la et montrons un état de chargement.
    const sectionName = editingSection; 
    setEditingSection(null); 
    setCorrectionInstruction("");

    try {
      const updatedPrompt = await requestCorrection(exercice.id, finalPrompt);
      setExercice((prev) => prev ? { ...prev, ...updatedPrompt } : null);
      alert(`✨ Section ${sectionName} mise à jour avec succès !`);
    } catch (error) {
      console.error(error);
      alert("Erreur lors de la modification de l'exercice.");
    } finally {
      setIsCorrecting(false);
    }
  };

  // Petit composant pour le bouton magique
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

  if (loading) return <div className="loading-container"><div className="spinner"></div> Chargement...</div>;
  if (err) return <div className="error-container">Erreur: {err}</div>;
  if (!exercice) return <div className="error-container">Aucun exercice trouvé.</div>;

  return (
    <div className="check-exercise-container">
        
      {/* --- Loader Global si correction en cours --- */}
      {isCorrecting && (
          <div className="global-loader-overlay">
              <div className="spinner"></div>
              <p>L'IA travaille sur vos modifications...</p>
          </div>
      )}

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
              <div className="card-header-actions">
                  <h1 className="exercise-title">{exercice.title}</h1>
                  {/* On peut aussi modifier l'énoncé si on veut */}
                  {mode === "professor" && <button className="magic-btn" onClick={() => setEditingSection("statement")}>🪄 Modifier Énoncé</button>}
              </div>
              <div className="exercise-statement">
                <strong>Énoncé :</strong>
                <p>{exercice.statement}</p>
              </div>
            </div>

            {/* Grille des Éditeurs */}
            <div className={`editors-grid ${mode === "professor" ? "three-cols" : "one-col"}`}>
              
              {/* Code Squelette */}
              <div className="editor-card">
                <div className="card-header-actions">
                    <h3>🧩 Code Squelette</h3>
                    {mode === "professor" && <MagicButton section="skeleton" />}
                </div>
                <Editor
                  height="600px"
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
                    <div className="card-header-actions">
                        <h3>✅ Solution Attendue</h3>
                        <MagicButton section="solution" />
                    </div>
                    <Editor
                      height="600px"
                      defaultLanguage="java"
                      value={exercice.solutionExample}
                      options={{ readOnly: true, minimap: { enabled: false }, scrollBeyondLastLine: false }}
                      className="monaco-wrapper"
                    />
                  </div>
                  <div className="editor-card">
                    <div className="card-header-actions">
                        <h3>🧪 Tests Unitaires</h3>
                        <MagicButton section="tests" />
                    </div>
                    <Editor
                      height="600px"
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
                        <h4>Feedback du Prof :</h4>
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

      {/* --- MODALE DE MODIFICATION (Overlay) --- */}
      {editingSection && (
          <div className="modal-overlay">
              <div className="modal-content">
                  <div className="modal-header">
                    <h3>🪄 Modification IA : {editingSection.toUpperCase()}</h3>
                    <button className="close-btn" onClick={() => setEditingSection(null)}>×</button>
                  </div>
                  
                  <p className="modal-desc">
                      Décrivez la modification souhaitée pour <strong>{editingSection}</strong>.<br/>
                      L'IA s'assurera que le reste du code reste cohérent.
                  </p>
                  
                  <textarea 
                      className="modal-textarea"
                      autoFocus
                      value={correctionInstruction}
                      onChange={(e) => setCorrectionInstruction(e.target.value)}
                      placeholder="Ex : Ajoute un cas limite, change le nom de la variable..."
                      rows={4}
                  />
                  
                  <div className="modal-actions">
                      <Button label="Annuler" variant="ghost" onClick={() => setEditingSection(null)} />
                      <Button 
                        label="✨ Générer les changements" 
                        onClick={handleTargetedCorrection} 
                        disabled={!correctionInstruction.trim()}
                      />
                  </div>
              </div>
          </div>
      )}

    </div>
  );
}