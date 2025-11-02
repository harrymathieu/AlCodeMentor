import { useState, useRef } from "react";
import { getExercices } from "../services/ExerciseService";
import type { Exercice } from "../types/Exercice";
import { SelectField, Button } from "@react-ui-org/react-ui";

export function ExerciceList({
  professorOptions,
  initialFilter,
}: {
  professorOptions?: { label: string; value: number | "" }[]; // fournir depuis parent si dispo
  initialFilter?: { difficulty?: string; professorId?: number };
}) {
  const [difficulty, setDifficulty] = useState<string | undefined>(initialFilter?.difficulty);
  const [professorId, setProfessorId] = useState<number | undefined>(initialFilter?.professorId);
  const [exercices, setExercices] = useState<Exercice[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const controllerRef = useRef<AbortController | null>(null);

  const handleSearch = async () => {
    controllerRef.current?.abort();
    const controller = new AbortController();
    controllerRef.current = controller;
    setLoading(true);
    setError(null);

    try {
      const data = await getExercices({
        difficulty,
        professorId,
        signal: controller.signal,
      });
      setExercices(data);
    } catch (err: any) {
      if (err.name !== "AbortError") setError(err.message ?? "Erreur");
    } finally {
      if (!controller.signal.aborted) setLoading(false);
    }
  };

  return (
    <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
      <div style={{ display: "flex", gap: 12, alignItems: "center" }}>
        <SelectField
          placeholder="Niveau"
          value={difficulty ?? ""}
          onChange={(e) => {
            const v = (e.target as HTMLSelectElement).value;
            setDifficulty(v === "" ? undefined : v);
          }}
          options={[
            { label: "Tous", value: "" },
            { label: "M1", value: "M1" },
            { label: "M2", value: "M2" },
          ]}
        />

        <SelectField
          placeholder="Professeur"
          value={professorId ?? ""}
          onChange={(e) => {
            const v = (e.target as HTMLSelectElement).value;
            setProfessorId(v === "" ? undefined : Number(v));
          }}
          options={
            professorOptions ?? [
              { label: "Tous", value: "" },
            ]
          }
        />

        <Button color="dark" label="Afficher" onClick={handleSearch} />
      </div>

      <div>
        {loading && <div>Chargement…</div>}
        {error && <div style={{ color: "red" }}>Erreur : {error}</div>}
        {!loading && !error && exercices.length === 0 && <div>Aucun exercice</div>}
        {!loading && !error && exercices.length > 0 && (
          <ul>
            {exercices.map((e) => (
              <li key={e.id ?? e.titre}>
                <strong>{e.titre}</strong> — Difficulté: {e.difficulty}{" "}
                {e.professor ? `— ${e.professor.firstname ?? ""} ${e.professor.lastname ?? ""}` : ""}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}