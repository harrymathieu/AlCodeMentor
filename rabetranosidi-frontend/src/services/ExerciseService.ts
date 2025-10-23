import type { Exercice } from "../types/Exercice";

const API_URL = "http://localhost:8080/exercises";

export type ExerciseFilter = {
  level?: string;
  studentId?: number;
  professorId?: number;
  query?: string;
  signal?: AbortSignal;
};

export async function getExercices(filter?: ExerciseFilter): Promise<Exercice[]> {
  const params = new URLSearchParams();
  if (filter?.level) params.set("level", filter.level);
  if (filter?.studentId !== undefined) params.set("studentId", String(filter.studentId));
  if (filter?.professorId !== undefined) params.set("professorId", String(filter.professorId));
  if (filter?.query) params.set("query", filter.query);

  const url = params.toString() ? `${API_URL}?${params.toString()}` : API_URL;
  // exemple : "http://localhost:8080/exercises?query=deuxi%C3%A8me+max"

  const res = await fetch(url, { signal: filter?.signal });
  if (!res.ok) throw new Error("Erreur de chargement des exercices");
  return res.json();
}