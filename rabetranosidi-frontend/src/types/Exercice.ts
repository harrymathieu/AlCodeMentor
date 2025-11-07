import type { Submission } from "./Submission";

export interface Exercice {
    id : number;
    title : string;
    statement : string;
    difficulty : string;
    skeletonCode : string;
    solutionExample : string;
    professorId?: number;
    submission?: Submission[];
}