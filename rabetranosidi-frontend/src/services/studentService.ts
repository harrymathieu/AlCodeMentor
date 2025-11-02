import type { Student } from "../types/Student";


const API_URL = "http://localhost:8080/students"; // ton serveur Quarkus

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


