import { useEffect, useState } from "react";
import type { Exercice } from "../types/Exercice";
import { useNavigate, useParams } from "react-router-dom";
import { getExerciceById } from "../services/ExerciseService";
import Editor from "@monaco-editor/react";
import { Button } from "@react-ui-org/react-ui";
import { checkIfAlreadySubmitted } from "../services/SubmissionService";
import { executeStudentCode, submitStudentCode } from "../services/studentService";
import type { ExecutionResult } from "../types/ExecutionResult";

import "../CSS/SubmitPage.css";

export function SubmitPage({}) {
  const navigate = useNavigate();
  const { studentId, id } = useParams();
  
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [studentCode, setStudentCode] = useState<string>("");
  
  const [result, setResult] = useState<ExecutionResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [isSubmitted, setIsSubmitted] = useState(false);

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

  if (!exercice) return <div className="submit-page-container">Chargement de l'exercice...</div>;

  // Helper pour déterminer la classe de résultat
  const isResultSuccess = result?.compiled && result?.testsPassed;

  return (
    <div className="submit-page-container">
      <header className="submit-header">
        <h1>{exercice.title}</h1>
        <div className="statement-box">
          <strong>Énoncé :</strong>
          <p className="statement-text">{exercice.statement}</p>
        </div>
      </header>

      <div className="main-grid">
        
        {/* ZONE EDITEUR */}
        <div className="editor-wrapper">
          <div className="editor-header">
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
        <div className="actions-bar">
          <Button
            label="Retour"
            onClick={() => navigate(`/students/${studentId}`)}
            variant="outlined"
          />
          
          <div className="spacer"></div>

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
          <div className={`result-box ${isResultSuccess ? 'success' : 'failure'}`}>
            <h3 className={`result-title ${isResultSuccess ? 'success' : 'failure'}`}>
              {isResultSuccess ? "Succès : Tous les tests sont passés !" : "Résultat de l'exécution :"}
            </h3>

            {/* CAS 1 : Erreur de Compilation */}
            {!result.compiled && (
              <div className="compilation-error-block">
                <strong>❌ Erreur de Compilation :</strong>
                <pre className="compilation-output">
                  {result.compilationOutput}
                </pre>
              </div>
            )}

            {/* CAS 2 : Compilation OK mais Tests KO */}
            {result.compiled && !result.testsPassed && (
              <div>
                <strong className="test-failures-title">⚠️ Tests Échoués :</strong>
                <ul className="test-failures-list">
                  {(result.testFailures || []).map((fail, idx) => (
                    <li key={idx} className="test-failure-item">
                      {fail}
                    </li>
                  ))}
                </ul>
                
                {(!result.testFailures || result.testFailures.length === 0) && (
                    <div className="warning-box">
                        <strong>Attention :</strong> Le code compile, mais aucun test n'a pu être exécuté.<br/>
                        Vérifiez que vous avez bien respecté le nom de la classe et les signatures des méthodes demandées dans l'énoncé.
                    </div>
                )}
              </div>
            )}
            
             {/* CAS 3 : Compilation OK et Tests OK */}
             {isResultSuccess && (
              <div className="success-message">
                 Félicitations, votre code respecte toutes les consignes ! Vous pouvez le soumettre.
              </div>
            )}
          </div>
        )}

      </div>
    </div>
  );
}