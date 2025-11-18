import { Editor } from "@monaco-editor/react";
import { deleteExerciseById, getExerciceById, getExerciseBySubmissionId } from "../services/ExerciseService";
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import type { Exercice } from "../types/Exercice";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import type { Submission } from "../types/Submission";
import { getSubmission, getSubmissionsByExerciseId } from "../services/SubmissionService";
import { Table, Button } from "@react-ui-org/react-ui";
import type { Student } from "../types/Student";


export function CheckExercise({ mode }: { mode: "student" | "professor" }) {
  const { id, submissionId, studentId } = useParams();
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [submissionResult, setSubmissionResult] = useState<Submission | null>(null);
  const [activeTab, setActiveTab] = useState<"details" | "submissions">("details");
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState<string | null>(null);
  const [submissions, setSubmissions] = useState<Submission[]>([]);
  const navigator = useNavigate();

  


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
              {mode === "professor"&&
                <TabsItem label="Supprimer" onClick={() => {
                if (!exercice) return;
                alert("L'exercice va être supprimé.");
                deleteExerciseById(exercice.id).then(() => {navigator(-1);});
              }} />
              }
              
              
            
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
                  <h3>Tests Unitaires :</h3>
                  <Editor
                    height="200px"
                    defaultLanguage="java"
                    value={exercice.testUnitary}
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
                    value={submissionResult?.codeSubmit ?? "Aucune soumission trouvée."}
                    options={{ readOnly: true, minimap: { enabled: false } }}
                  />
                  <div>
                    <h3>Résultat :</h3>
                    <p>Statut : {submissionResult ? submissionResult.status : "N/A"}</p>
                    <p>Note : {submissionResult ? submissionResult.grade ?? "N/A" : "N/A"}</p>
                    <p>Feedback : {submissionResult ? submissionResult.feedback ?? "N/A" : "N/A"}</p>
                  </div>
                </div>
              )}
              {mode === "professor" && (
                <div>
                  <h2>Soumissions des Étudiants</h2>
                  <Table
                    columns={[
                      { label: "Student",
                        name: "student",
                        format: (s : Student | undefined) => s ? `${s.firstname} ${s.lastname}` : "-", 
                      },
                      { label: "Titre de l'exercice", name: "exercise", format: (ex: any) => ex?.title ?? "-" },
                      { label: "Statut", name: "status" },
                      { label: "Note", name: "grade" },
                      { label: "Soumis le", name: "dateSubmission", format: (d: string) => new Date(d).toLocaleString() },
                      {
                        label: "Actions",
                        name: "id",
                        format: (subId: number) => {
                          const row = submissions.find(s => s.id === subId);
                          return (
                            <Button
                              label="Voir le code"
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
              )}
            </div>
          )}
        </>
      )}
    </div>
  );
}

