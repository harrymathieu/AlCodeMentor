import type { Professor } from "./Professor";
import type { Submission } from "./Submission";

export interface Exercice {
    id : number;
    titre : string;
    statement : string;
    difficulty : string;
    squeletteCode : string;
    solutionExample : string;
    professor?: Professor; // ou juste professorId: number si le backend renvoie l'id seulement
    submission?: Submission[];
}