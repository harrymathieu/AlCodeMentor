import type { Professor } from "./Professor";
import type { Submission } from "./Submission";

export interface Exercice {
    id : number;
    title : string;
    statement : string;
    difficulty : string;
    skeletonCode : string;
    solutionExample : string;
    testUnitary : string
    professor : Professor
    submission?: Submission[];
    validated?: boolean;
}