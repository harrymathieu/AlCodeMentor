import { use, useEffect, useState } from "react";
import { getSubmissionsByStudent } from "../services/SubmissionService";
import { Table, Button } from "@react-ui-org/react-ui";
import { useNavigate } from "react-router-dom";


export function SubmissionList(
     {mode}: {mode: "student" | "professor"}
) {
  const [submissions, setSubmissions] = useState<any[]>([]);
  const navigator = useNavigate();
  useEffect(() => {
    const submissionStudent = async () => {
      if (mode === "student") {
        const studentId = localStorage.getItem("studentId");
        if (!studentId) return;
        const submissions = await getSubmissionsByStudent(Number(studentId));
        setSubmissions(submissions);
      } else if (mode === "professor") {
        const professorId = localStorage.getItem("professorId");
        if (!professorId) return;
        
      }
    };
    submissionStudent();
  }, []);

  return (
    <>
      {mode === "student" && (
        <div>
        <Table
            columns={[
              { label: "ID", name: "id" },
            { label: "Titre de l'exercice", name: "exercise", format: (ex: any) => ex?.title ?? "-" },
            { label: "Statut", name: "status" },
            { label: "Note", name: "grade" },
            { label: "Soumis le", name: "dateSubmission", format: (d: string) => new Date(d).toLocaleString() },
            {
            label: "Actions",
            name: "id",
            format: (id: number) => (
              <Button
                label="Voir le code"
                onClick={() => navigator(`/students/${localStorage.getItem("studentId")}/submission/${id}`)}
              />
              )
            }
          ]}
            rows={submissions}
          />
        </div>
      )}




      {mode === "professor" && (
        <Table
          columns={[
            { label: "ID", name: "id" },
            { label: "Titre de l'exercice", name: "exercise", format: (ex: any) => ex?.title ?? "-" },
            { label: "Statut", name: "status" },
            { label: "Note", name: "grade" },
            { label: "Soumis le", name: "dateSubmission", format: (d: string) => new Date(d).toLocaleString() },
            {
            label: "Actions",
            name: "id",
            format: (id: number) => (
              <Button
                label="Voir le code"
                onClick={() => navigator(`/professor/${localStorage.getItem("professorId")}/submission/${id}`)}
              />
              )
            }

          ]}
          rows={submissions}
        />


      )}
    </>
  );
}