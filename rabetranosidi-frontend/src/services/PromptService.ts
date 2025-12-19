import type { ExecutionResult } from "../types/ExecutionResult";
import type { Exercice } from "../types/Exercice";
import type { Prompt } from "../types/Prompt";

export const API_URL = `${import.meta.env.VITE_API_URL || ""}/api/prompts`;

export async function addPrompt(text: string, professorid?: number): Promise<Prompt> {
  const res = await fetch(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ textPrompt: text, professorId: professorid })
  });
  if (!res.ok) throw new Error("Erreur LLM");
  return res.json(); 
}

export async function getExercisePrompts(promptID: number): Promise<Exercice> {
    const res = await fetch(`${API_URL}/${promptID}/exercise`);
    if (!res.ok) throw new Error("Erreur de récupération de l'exercice");
    return res.json();
}

export async function regenerate(id: number, newTextPrompt: string): Promise<Prompt> {
  const res = await fetch(`${API_URL}/${id}/regenerate`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ textPrompt: newTextPrompt })
  });
  if (!res.ok) throw new Error("Erreur lors de la régénération du prompt");
  return res.json();
}

export async function checkExercise(id: number):Promise<ExecutionResult> {
  const res = await fetch(`${API_URL}/${id}/check`,{
    method: "POST",
    headers: { "Content-Type": "application/json" },
  }
  );
  if(!res.ok) throw new Error("Erreur sur la compilation des exercices générés");
  return res.json();
}


export async function requestCorrection(id: number, feedbackInstruction: string) : Promise<Prompt> {
  const res = await fetch(`${API_URL}/${id}/correction`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ instruction: feedbackInstruction })
  });
  if (!res.ok) throw new Error("Erreur lors de la régénération du prompt");
  return res.json();
}

export async function deletePrompt(id: number): Promise<void> {
  const res = await fetch(`${API_URL}/${id}`, {
    method: "DELETE",
  });
  if (!res.ok) throw new Error("Erreur lors de la suppression du prompt");
}