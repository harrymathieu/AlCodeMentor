import type { Submission } from "../types/Submission";

const API_URL = "http://localhost:8080/submissions";


export async function submitCode(studentId: number, exerciseId: number, code: string) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      studentId,
      exerciseId,
      codeSubmit: code
    })
  });

  if (!response.ok) {
    throw new Error("Failed to submit code");
  }

  return response.json();
}

export async function getSubmissions(): Promise<Submission[]> {
  const res = await fetch(API_URL);
  if (!res.ok) throw new Error("Erreur de récupération des soumissions");
  return res.json();
}

export async function getSubmissionById(submissionId: number): Promise<Submission> {
  const res = await fetch(`${API_URL}/${submissionId}`);
  if (!res.ok) throw new Error("Erreur de récupération de la soumission");
  return res.json();
}

export async function getSubmissionsByExerciseId(exerciseId: number): Promise<Submission[]> {
  const res = await fetch(`${API_URL}/exercises/${exerciseId}`);
  if (!res.ok) throw new Error("Erreur de récupération des soumissions de l'exercice");
  return res.json();
}

export async function getSubmission(studentId: number, exerciseId: number): Promise<Submission> {
  const param = new URLSearchParams();
  param.append("studentId", studentId.toString());
  param.append("exerciseId", exerciseId.toString());
  const res = await fetch(`${API_URL}/by-student-exercise?${param.toString()}`);
  if (!res.ok) throw new Error("Erreur de récupération de la soumission");
  return res.json();
}

export async function getSubmissionsByStudent(studentId: number): Promise<Submission[]> {
  const res = await fetch(`${API_URL}/students/${studentId}`);
  if (!res.ok) throw new Error("Erreur de récupération des soumissions de l'étudiant");
  return res.json();
}

export async function checkIfAlreadySubmitted(studentId: number, exerciseId: number): Promise<boolean> {
  const sub = await getSubmission(studentId, exerciseId);
  return sub !== null && sub !== undefined;
}
