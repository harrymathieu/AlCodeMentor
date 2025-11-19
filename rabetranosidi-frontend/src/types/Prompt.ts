import type { Exercice } from "./Exercice";
import type { Professor } from "./Professor";

export interface Prompt {
    id: number;
    textPrompt: string;
    responseLLM: string;
    modeleLLM: string;
    dateGeneration: string;
    exercise : Exercice;
    professor : Professor;
    exerciseId: number;
    professorId: number;
}