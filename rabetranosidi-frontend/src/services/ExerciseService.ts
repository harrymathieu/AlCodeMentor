import type { Exercice } from "../types/Exercice";

const API_URL = "http://localhost:8080/exercises";

export type ExerciseFilter = {
  difficulty?: string;     // <-- nom aligné avec le back
  professorId?: number;
  signal?: AbortSignal;
};

export async function getExercices(filter?: ExerciseFilter): Promise<Exercice[]> {
  const params = new URLSearchParams();
  if (filter?.difficulty) params.set("difficulty", filter.difficulty);
  if (filter?.professorId !== undefined) params.set("professorId", String(filter.professorId));

  const url = params.toString() ? `${API_URL}?${params.toString()}` : API_URL;
  const res = await fetch(url, { signal: filter?.signal });
  if (!res.ok) throw new Error("Erreur de chargement des exercices");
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
