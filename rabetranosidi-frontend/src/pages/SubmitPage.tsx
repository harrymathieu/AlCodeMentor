import { useEffect, useState } from "react";
import type { Exercice } from "../types/Exercice";
import { useNavigate, useParams } from "react-router-dom";
import { getExerciceById } from "../services/ExerciseService";
import Editor from "@monaco-editor/react";
import { Button } from "@react-ui-org/react-ui";
import { checkIfAlreadySubmitted } from "../services/SubmissionService";
import { executeStudentCode, submitStudentCode, askAiToFixCode } from "../services/studentService";
import type { ExecutionResult } from "../types/ExecutionResult";

export function SubmitPage({}) {
  const navigate = useNavigate();
  const { studentId, id } = useParams();
  
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [studentCode, setStudentCode] = useState<string>("");
  
  const [result, setResult] = useState<ExecutionResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [isSubmitted, setIsSubmitted] = useState(false);

  // État pour le chargement de la correction IA
  //const [fixing, setFixing] = useState(false);

  useEffect(() => {
    const fetchData = async () => {
      if (!id || !studentId) return;
      
      const data = await getExerciceById(Number(id));
      setExercice(data);
      setStudentCode(data.skeletonCode);

      const already = await checkIfAlreadySubmitted(Number(studentId), Number(id));
      if (already) {
        setIsSubmitted(true);
      }
    };
    fetchData();
  }, [id, studentId]);

  // --- ACTION : TESTER (Sandbox) ---
  const handleRun = async () => {
    if (!id) return;
    setLoading(true);
    setResult(null);
    try {
      const res = await executeStudentCode(Number(id), studentCode);
      setResult(res);
    } catch (e) {
      alert("Erreur technique lors de l'exécution");
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  // --- ACTION : CORRECTION IA (Complété et Corrigé) ---


  // --- ACTION : SOUMETTRE (Final) ---
  const handleSubmit = async () => {
    if (!id || !studentId) return;
    if (!confirm("Voulez-vous vraiment soumettre votre réponse ?")) return;

    setLoading(true);
    try {
      const res = await submitStudentCode(Number(studentId), Number(id), studentCode);
      setResult(res);
      setIsSubmitted(true);
      
      if (res.compiled && res.testsPassed) {
        alert("Bravo ! Code valide et soumis 🚀");
      } else {
        alert("Code soumis, mais il contient des erreurs.");
      }
    } catch (e) {
      alert("Erreur lors de la soumission");
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  if (!exercice) return <div style={{ padding: 20 }}>Chargement de l'exercice...</div>;

  // Afficher le bouton IA si on a des erreurs (Compilation KO ou Tests KO)
  const showAiButton = result && (!result.compiled || !result.testsPassed);

  return (
    <div style={{ padding: 20, maxWidth: "1200px", margin: "0 auto" }}>
      <header style={{ marginBottom: 20 }}>
        <h1>{exercice.title}</h1>
        <div style={{ backgroundColor: "#f5f5f5", padding: "15px", borderRadius: "8px", borderLeft: "4px solid #3b82f6" }}>
          <strong>Énoncé :</strong>
          <p style={{ whiteSpace: "pre-wrap", marginTop: 5 }}>{exercice.statement}</p>
        </div>
      </header>

      <div style={{ display: "grid", gridTemplateColumns: "1fr", gap: "20px" }}>
        
        {/* ZONE EDITEUR */}
        <div style={{ border: "1px solid #ddd", borderRadius: "8px", overflow: "hidden" }}>
          <div style={{ background: "#eee", padding: "8px 12px", borderBottom: "1px solid #ddd", fontWeight: "bold" }}>
            Votre Code Java
          </div>
          <Editor
            height="400px"
            defaultLanguage="java"
            theme="light"
            value={studentCode}
            onChange={(val) => setStudentCode(val ?? "")}
            options={{ minimap: { enabled: false }, fontSize: 14 }}
          />
        </div>

        {/* BARRE D'ACTIONS */}
        <div style={{ display: "flex", gap: 12, alignItems: "center" }}>
          <Button
            label="Retour"
            onClick={() => navigate(`/students/${studentId}`)}
            variant="outlined"
          />
          
          <div style={{ flex: 1 }}></div>

          {/* Bouton IA (Visible seulement si erreur) */}
          
          <Button
            label={loading ? "Exécution..." : "▶️ Tester mon code"}
            onClick={handleRun}
            disabled={loading || isSubmitted } 
            color="warning" 
          />

          <Button
            label={isSubmitted ? "✅ Déjà Soumis" : "💾 Soumettre ma réponse"}
            onClick={handleSubmit}
            disabled={loading || isSubmitted }
            color="primary"
          />
        </div>

        {/* ZONE DE RÉSULTAT (CONSOLE) */}
        {result && (
          <div style={{ 
            marginTop: 20,
            padding: 15, 
            borderRadius: 8, 
            background: result.compiled && result.testsPassed ? "#ecfdf5" : "#fef2f2",
            border: `1px solid ${result.compiled && result.testsPassed ? "#10b981" : "#ef4444"}`
          }}>
            <h3 style={{ margin: "0 0 10px 0", color: result.compiled && result.testsPassed ? "#047857" : "#b91c1c" }}>
              {result.compiled && result.testsPassed ? "Succès : Tous les tests sont passés !" : "Résultat de l'exécution :"}
            </h3>

            {/* CAS 1 : Erreur de Compilation */}
            {!result.compiled && (
              <div>
                <strong style={{ display:'block', marginBottom: 5 }}>❌ Erreur de Compilation :</strong>
                <pre style={{ 
                    background: "#2d2d2d", 
                    color: "#f87171", 
                    padding: 15, 
                    borderRadius: 5, 
                    overflowX: "auto",
                    fontFamily: "monospace",
                    fontSize: "0.9rem"
                }}>
                  {result.compilationOutput}
                </pre>
              </div>
            )}

            {/* CAS 2 : Compilation OK mais Tests KO */}
            {result.compiled && !result.testsPassed && (
              <div>
                <strong style={{ color: "#b45309" }}>⚠️ Tests Échoués :</strong>
                <ul style={{ listStyleType: "none", padding: 0, marginTop: 5 }}>
                  {/* Utilisation sécurisée de testFailures (attention à la typo s vs pas s dans votre backend) */}
                  {(result.testFailures || []).map((fail, idx) => (
                    <li key={idx} style={{ 
                      background: "#fff", 
                      border: "1px solid #fecaca", 
                      padding: "8px", 
                      marginBottom: "4px", 
                      borderRadius: "4px",
                      color: "#991b1b",
                      fontFamily: "monospace"
                    }}>
                      {fail}
                    </li>
                  ))}
                </ul>
                
                {/* Message spécial si aucun test n'est trouvé (Erreur fréquente chez les étudiants) */}
                {(!result.testFailures || result.testFailures.length === 0) && (
                    <div style={{ 
                        marginTop: 10, 
                        padding: 10, 
                        backgroundColor: "#fff7ed", 
                        borderLeft: "4px solid #f97316",
                        color: "#9a3412"
                    }}>
                        <strong>Attention :</strong> Le code compile, mais aucun test n'a pu être exécuté.<br/>
                        Vérifiez que vous avez bien respecté le nom de la classe et les signatures des méthodes demandées dans l'énoncé.
                    </div>
                )}
              </div>
            )}
            
             {/* CAS 3 : Compilation OK et Tests OK */}
             {result.compiled && result.testsPassed && (
              <div style={{ color: "#047857", fontWeight: "bold" }}>
                 Félicitations, votre code respecte toutes les consignes ! Vous pouvez le soumettre.
              </div>
            )}
          </div>
        )}

      </div>
    </div>
  );
}