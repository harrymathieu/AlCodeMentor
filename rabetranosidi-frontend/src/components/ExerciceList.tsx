import { useEffect, useState } from "react";
import { getExercices } from "../services/ExerciseService";
import type { Exercice } from "../types/Exercice";
import { Table } from "@react-ui-org/react-ui";

export function ExerciceList({
  professorId,
  difficulty
}: {
  professorId?: number;
  difficulty?: string;
}) {

  const [exercices, setExercices] = useState<Exercice[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    getExercices({ professorId, difficulty })
      .then((data) => setExercices(data))
      .finally(() => setLoading(false));
  }, [professorId, difficulty]); // <--- refetch à chaque changement

  if (loading) return <div>Chargement...</div>;
  if (exercices.length === 0) return <div>Aucun exercice trouvé</div>;

  return (
    <Table
      columns={[
        { label: "ID", name: "id" },
        { label: "Titre", name: "title" },
        { label: "Difficulté", name: "difficulty" },
        {
          label: "Professeur",
          name: "professor",
          format: (p) => p ? `${p.firstname} ${p.lastname}` : "-",
        },
      ]}
      rows={exercices}
    />
  );
}
