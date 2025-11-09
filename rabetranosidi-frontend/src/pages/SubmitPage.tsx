import { use, useEffect, useState } from "react";
import type { Exercice } from "../types/Exercice";
import { useNavigate, useParams } from "react-router-dom";
import { getExerciceById } from "../services/ExerciseService";
import Editor from "@monaco-editor/react";
import { Button } from "@react-ui-org/react-ui";
import { submitCode } from "../services/Submission";




export function SubmitPage({}) {
  const navigate = useNavigate();
  const {studentId, id } = useParams();
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const [studentCode, setStudentCode] = useState<string>("");

  useEffect(() => {
    const fetchExercice = async () => {
      const data = await getExerciceById(Number(id));
      setExercice(data);
      setStudentCode(data.skeletonCode);
    };
    fetchExercice();
  }, [id]);

  return (
    <div style={{padding:20}}>
      <h1>{exercice?.title}</h1>
      <p>{exercice?.statement}</p>

      <h3>Votre code :</h3>

      <Editor
        height="400px"
        defaultLanguage="java"
        value={studentCode}
        onChange={(val) => setStudentCode(val ?? "")}
      />

      <br />
      <Button label="Retour" onClick={async () => {
        await submitCode(Number(studentId), Number(id), studentCode);
        navigate(`/students/${studentId}`);
      }} />

    </div>
  );
}
