import { Editor } from "@monaco-editor/react";
import { getExerciceById, getExerciseBySubmissionId } from "../services/ExerciseService";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import type { Exercice } from "../types/Exercice";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import type { Submission } from "../types/Submission";
import { getSubmission } from "../services/SubmissionService";

export function CheckExercise({ mode }: { mode: "student" | "professor" }) {
  const { id, submissionId, studentId: studentIdParam } = useParams();
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [submissionResult, setSubmissionResult] = useState<Submission | null>(null);
  const [activeTab, setActiveTab] = useState<"details" | "submissions">("details");
  const [studentId, setStudentId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);

  
  useEffect(() => {
    if (mode !== "student") return;
    const sid = studentIdParam ?? localStorage.getItem("studentId");
    setStudentId(sid ?? null);
  }, [mode, studentIdParam]);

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
        } else {
          const sid = studentIdParam ?? localStorage.getItem("studentId");
          if (!sid) throw new Error("Student ID manquant");
          if (!submissionId) throw new Error("Submission ID manquant");

          const exo = await getExerciseBySubmissionId(Number(submissionId));
          if (mounted) setExercice(exo);

          if (id) {
            const sub = await getSubmission(Number(sid), Number(id));
            if (mounted) setSubmissionResult(sub);
          }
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
  }, [mode, id, submissionId, studentIdParam]);

  return (
    <div style={{ padding: 20 }}>
      {loading && <div>Chargement…</div>}
      {!loading && err && <div style={{ color: "red" }}>Erreur: {err}</div>}
      {!loading && !err && !exercice && <div>Aucun exercice</div>}
      {!loading && !err && exercice && (
        <>
          <Tabs>
            <TabsItem label="Détails de l'exercice" onClick={() => setActiveTab("details")} />
            <TabsItem
              label={mode === "professor" ? "Soumissions des étudiants" : "Ma soumission"}
              onClick={() => setActiveTab("submissions")}
            />
            <TabsItem label="Retour" onClick={() => window.history.back()} />
          </Tabs>

          {activeTab === "details" && (
            <>
              <h1>{exercice.title}</h1>
              <p>{exercice.statement}</p>

              <h3>Code Squelette :</h3>
              <Editor
                height="200px"
                defaultLanguage="java"
                value={exercice.skeletonCode}
                options={{ readOnly: true, minimap: { enabled: false } }}
              />
              {mode === "professor" && (
                <>
                  <h3>Solution Attendue :</h3>
                  <Editor
                    height="200px"
                    defaultLanguage="java"
                    value={exercice.solutionExample}
                    options={{ readOnly: true, minimap: { enabled: false } }}
                  />
                </>
              )}
            </>
          )}

          {activeTab === "submissions" && (
            <div>
              {mode === "student" && (
                <div>
                  <h2>Ma Soumission</h2>
                  <Editor
                    height="200px"
                    defaultLanguage="java"
                    value={submissionResult ? submissionResult.codeSubmit : "Aucune soumission trouvée."}
                    options={{ readOnly: true, minimap: { enabled: false } }}
                  />
                </div>
              )}
              {mode === "professor" && (
                <div>
                  <h2>Soumissions des Étudiants</h2>
                  <p>Liste des soumissions des étudiants pour cet exercice.</p>
                </div>
              )}
            </div>
          )}
        </>
      )}
    </div>
  );
}