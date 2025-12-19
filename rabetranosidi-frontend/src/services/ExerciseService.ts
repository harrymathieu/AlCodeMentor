import type { Exercice } from "../types/Exercice";

export const API_URL = `${import.meta.env.VITE_API_URL || ""}/api/exercises`;


export type ExerciseFilter = {
  difficulty?: string;     // <-- nom aligné avec le back
  professorId?: number;
  signal?: AbortSignal;
};

export async function getAllExercices(): Promise<Exercice[]> {
  const res = await fetch(API_URL);
  if (!res.ok) throw new Error("Erreur de chargement des exercices");
  return res.json();
}

export async function getExercices(filter: ExerciseFilter = {}): Promise<Exercice[]> {
  const params = new URLSearchParams();
  if (filter.difficulty) params.append("difficulty", filter.difficulty);
  if (filter.professorId) params.append("professorId", filter.professorId.toString());

  const url = params.toString()
    ? `${API_URL}?${params.toString()}`
    : API_URL; 
  const res = await fetch(url, {
    signal: filter.signal,
  });

  if (!res.ok) throw new Error("Erreur de chargement des exercices avec filtre");
  return res.json();
}


export async function addExercice(exercise: Omit<Exercice, "id">): Promise<Exercice> {
  const res = await fetch(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(exercise),
  });
  if (!res.ok) throw new Error("Erreur lors de la création de l'exercice");
  return res.json();
}

export async function getExerciceById(id: number): Promise<Exercice> {
    console.log("Fetching exercices with URL:", `${API_URL}/${id}`);

  const res = await fetch(`${API_URL}/${id}`);
  if (!res.ok) throw new Error("Erreur de chargement de l'exercice par ID");
  return res.json();
}

export async function getExerciseBySubmissionId(submissionId: number): Promise<Exercice> {
  const res = await fetch(`${API_URL}/submissions/${submissionId}`);
  if (!res.ok) throw new Error("Erreur de chargement de l'exercice par ID de soumission");
  return res.json();
}

export async function deleteExerciseById(id: number): Promise<void> {
  const res = await fetch(`${API_URL}/${id}`, {
    method: "DELETE",
  });
  if (!res.ok) throw new Error("Erreur lors de la suppression de l'exercice");
}

export async function validate(id: number): Promise<Exercice> {
  const res = await fetch(`${API_URL}/${id}/validate`, {
    method: "PATCH",
  });
  if (!res.ok) throw new Error("Erreur lors de la validation de l'exercice");
  return res.json();
}