import { useEffect, useState } from "react";
import type { Exercice } from "../types/Exercice";
import { useNavigate, useParams } from "react-router-dom";
import { getExerciceById } from "../services/ExerciseService";
import Editor from "@monaco-editor/react";
import { Button } from "@react-ui-org/react-ui";
import { checkIfAlreadySubmitted, submitCode } from "../services/SubmissionService";




export function SubmitPage({}) {
  const navigate = useNavigate();
  const {studentId, id } = useParams();
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [studentCode, setStudentCode] = useState<string>("");
  const [submissionResult, setSubmissionResult] = useState<string | null>(null);

  useEffect(() => {
    const fetchExercice = async () => {
      const data = await getExerciceById(Number(id));
      setExercice(data);
      setStudentCode(data.skeletonCode);
    };
    const alreadysubmitted = async () => {
      const result = await checkIfAlreadySubmitted(Number(studentId), Number(id));
      if (result) {
        setSubmissionResult("Déjà soumis");
      }
    };
    fetchExercice();
    alreadysubmitted();
  }, [id, studentId]);

  return (
    <div style={{ padding: 20 }}>
      {!exercice && <div>Chargement…</div>}
      {exercice && (
        <>
          <h1>{exercice.title}</h1>
          <p>{exercice.statement}</p>

          <h3>Votre code :</h3>
          <Editor
            height="300px"
            defaultLanguage="java"
            value={studentCode}
            onChange={(val) => setStudentCode(val ?? "")}
          />

          <br />
          <div style={{ display: "flex", gap: 12, marginTop: 8 }}>
            <Button
              label="Retour"
              onClick={() => navigate(`/students/${studentId}`)}
            />
            {submissionResult ? (
              <Button label="Soumis" disabled={true} />
            ) : (
              <Button
                label="Soumettre"
                color="primary"
                onClick={async () => {
                  const res = await submitCode(
                    Number(studentId),
                    Number(id),
                    studentCode
                  );
                  alert(res ? "Code soumis avec succès !" : "Échec de la soumission.");
                  if (res) setSubmissionResult("Déjà soumis");
                }}
              />
            )}
          </div>
        </>
      )}
    </div>
  );
}
