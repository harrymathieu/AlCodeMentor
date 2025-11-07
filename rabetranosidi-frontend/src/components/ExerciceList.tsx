import { useEffect, useState } from "react";
import { getExercices } from "../services/ExerciseService";
import type { Exercice } from "../types/Exercice";
import { Table } from "@react-ui-org/react-ui";

export function ExerciceList() {
  const [exercices, setExercices] = useState<Exercice[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getExercices().then((data) => {
      setExercices(data);
      setLoading(false);
    });
  }, []);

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
