import type { Professor } from "../types/Professor";

export const API_URL = `${import.meta.env.VITE_API_URL || ""}/api/professors`;

export async function addProfessor(payload: Omit<Professor, "id">): Promise<Professor> {
  const res = await fetch(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ firstname: payload.firstname, lastname: payload.lastname })
  });

  const text = await res.text(); 
  if (!res.ok) {
    throw new Error(`Erreur création professeur (${res.status}) ${text || ""}`);
  }

  return text ? JSON.parse(text) as Professor : (() => { throw new Error("Réponse backend vide (aucun JSON renvoyé)"); })();
}

export async function getProfessors(): Promise<Professor[]> {
  const res = await fetch(API_URL);
  if (!res.ok) throw new Error("Erreur de chargement des professeurs");
  return res.json();
}

export async function getProfessor(id: number): Promise<Professor> {
  const res = await fetch(`${API_URL}/${id}`);
  if (!res.ok) throw new Error(`Erreur de chargement du professeur ${id}`);
  return res.json();
}