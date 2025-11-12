import { use, useEffect, useState } from "react";
import { getSubmissionsByStudent } from "../services/SubmissionService";
import { Table, Button } from "@react-ui-org/react-ui";


export function SubmissionList(
    mode: "student" | "professor",  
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
        // Implémenter la récupération des soumissions pour le professeur si nécessaire
        console.log("Professor mode - implement fetching submissions if needed");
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
            data={submissions}
          />
        </div>
      )}




      {mode === "professor" && (
        <div>Affichage des soumissions pour le professeur</div>
      )}
    </>
  );
}