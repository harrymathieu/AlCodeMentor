import type { Student } from "./Student";
import type { Exercice } from "./Exercice";

export type SubmissionStatus = "ENVOYE" | "REUSSI" | "ECHEC";

export interface Submission {
  id?: number;
  studentId?: number;
  student?: Student;
  exerciseId?: number;
  exercise?: Exercice;
  codeSubmit?: string;
  status?: SubmissionStatus;
  grade?: number;
  feedback?: string;
  dateSubmission?: string; // ISO 8601 string (ex: "2025-10-22T14:30:00")
}