import { use, useEffect, useState } from "react";
import { getSubmissionsByStudent } from "../services/SubmissionService";
import { Table, Button } from "@react-ui-org/react-ui";


export function SubmissionList(
     {mode}: {mode: "student" | "professor"}
) {
  const [submissions, setSubmissions] = useState<any[]>([]);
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
              { label: "ID Soumission", name: "id" },
              { label: "ID Exercice", name: "exerciseId" },
              { label: "Date de Soumission", name: "submittedAt" },
              {label: "Statut", name: "status" },
            ]}
            rows={submissions}
          />
        </div>
      )}




      {mode === "professor" && (
        <Table
          columns={[
            { label: "ID Soumission", name: "id" },
            { label: "ID Exercice", name: "exerciseId" },
            { label: "Date de Soumission", name: "dateSubmission" },
            { label: "Statut", name: "status" },
          ]}
          rows={submissions}
        />

      )}
    </>
  );
}