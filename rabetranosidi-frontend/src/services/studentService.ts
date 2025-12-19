import type { Student } from "../types/Student";
import type { ExecutionResult } from "../types/ExecutionResult"; // Assure-toi de l'import

export const API_URL = `${import.meta.env.VITE_API_URL || ""}/api/students`;

export async function getStudents(): Promise<Student[]> {
  const res = await fetch(`${API_URL}`);
  if(!res) throw new Error("Erreur de chargement des etudiants");
  return res.json();
}

export async function addStudent(student: Omit<Student, "id">): Promise<Student> {
  const res = await fetch(`${API_URL}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(student)
  });
  if (!res.ok) throw new Error("Erreur d'ajout de l'étudiant");
  return res.json();
}

export async function getStudent(id: number): Promise<Student> {
  const res = await fetch(`${API_URL}/${id}`);
  if (!res.ok) throw new Error("Erreur de chargement de l'étudiant");
  return res.json();
}


/**
 * SANDBOX : Lancer le code pour voir si ça marche (sans sauvegarder)
 * POST /students/execute
 */
export async function executeStudentCode(exerciseId: number, code: string): Promise<ExecutionResult> {
  const res = await fetch(`${API_URL}/execute`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      exerciseId,
      studentCode: code
    })
  });
  if (!res.ok) throw new Error("Erreur lors de l'exécution du code");
  return res.json();
}


export async function submitStudentCode(studentId: number, exerciseId: number, code: string): Promise<ExecutionResult> {
  const res = await fetch(`${API_URL}/${studentId}/submit`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      exerciseId,
      studentCode: code
    })
  });
  if (!res.ok) throw new Error("Erreur lors de la soumission");
  return res.json();
}


export async function askAiToFixCode(exerciseId: number, code: string, errorLog: string): Promise<string> {
  const res = await fetch(`${API_URL}/fix`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      exerciseId,
      studentCode: code,
      errorLog
    })
  });
  
  if (!res.ok) {
    throw new Error("L'IA n'a pas pu corriger le code (Erreur " + res.status + ")");
  }

  return res.text(); 
}