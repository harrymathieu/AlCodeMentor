import type { Student } from "./Student";
import type { Exercice } from "./Exercice";

export type SubmissionStatus = "ENVOYE" | "REUSSI" | "ECHEC";

export interface Submission {
  id?: number;
  student?: Student;
  exercise?: Exercice;
  codeSubmit?: string;
  status?: SubmissionStatus;
  grade?: number;
  feedback?: string;
  dateSubmission?: string; 
}