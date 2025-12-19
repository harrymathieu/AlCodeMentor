import type { Professor } from "../types/Professor";

export const API_URL = `${import.meta.env.VITE_API_URL || ""}/api/professors`;

export async function addProfessor(payload: Omit<Professor, "id">): Promise<Professor> {
  const res = await fetch(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    // adapte ces clés si le backend attend autre chose (ex: prenom/nom)
    body: JSON.stringify({ firstname: payload.firstname, lastname: payload.lastname })
  });

  const text = await res.text(); // peut être vide en cas de 400
  if (!res.ok) {
    throw new Error(`Erreur création professeur (${res.status}) ${text || ""}`);
  }

  // si le backend ne renvoie pas de JSON, il faut corriger le backend (voir point 3)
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