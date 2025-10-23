import { useEffect, useState } from "react";
import { getExercices } from "../services/ExerciseService";
import type { Exercice } from "../types/Exercice";

export function ExerciceList({ filter }: { filter?: { level?: string; studentId?: number; query?: string } }) {
  const [exercices, setExercices] = useState<Exercice[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const controller = new AbortController();
    setLoading(true);
    setError(null);

    // getExercices doit accepter un filtre et éventuellement signal
    getExercices({ level: filter?.level, studentId: filter?.studentId, query: filter?.query, signal: controller.signal })
      .then(data => { if (!controller.signal.aborted) setExercices(data); })
      .catch(err => { if (!controller.signal.aborted) setError(err.message ?? "Erreur"); })
      .finally(() => { if (!controller.signal.aborted) setLoading(false); });

    return () => controller.abort();
  }, [filter?.level, filter?.studentId, filter?.query]);

  if (loading) return <div>Chargement…</div>;
  if (error) return <div>Erreur: {error}</div>;
  if (exercices.length === 0) return <div>Aucun exercice</div>;

  return (
    <ul>
      {exercices.map(e => (
        <li key={e.id ?? e.titre}>{e.titre} - Difficulté: {e.difficulty}</li>
      ))}
    </ul>
  );
}