import type { Exercice } from "../types/Exercice";
import type { Prompt } from "../types/Prompt";

export const API_URL = `${import.meta.env.VITE_API_URL}/prompts`;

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

export async function regenerate(promptId: number, newTextPrompt: string): Promise<Prompt> {
  const res = await fetch(`${API_URL}/${promptId}/regenerate`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ textPrompt: newTextPrompt })
  });
  if (!res.ok) throw new Error("Erreur lors de la régénération du prompt");
  return res.json();
}