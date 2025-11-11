import { useEffect, useState } from "react";
import { getExercices } from "../services/ExerciseService";
import type { Exercice } from "../types/Exercice";
import { Table, Button } from "@react-ui-org/react-ui";
import { useNavigate, useParams } from "react-router-dom";
import type { Professor } from "../types/Professor";

export function ExerciceList({
  professorId,
  difficulty,
  mode = "student" // 👈 par défaut
}: {
  professorId?: number;
  difficulty?: string;
  mode?: "student" | "professor";
}) {
  const navigate = useNavigate();
  const { id: studentId } = useParams();

  const [exercices, setExercices] = useState<Exercice[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchEx() {
      setLoading(true);
      const data = await getExercices({ professorId, difficulty });
      setExercices(data);
      setLoading(false);
    }

    fetchEx();
  }, [professorId, difficulty]);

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
          format: (p: Professor | undefined) => p ? `${p.firstname} ${p.lastname}` : "-",
        },
        {
          label: "Actions",
          name: "id",
          format: (id: number) => {
            if (mode === "student") {
              return (
                
                <Button
                  label="Ouvrir"
                  onClick={() => navigate(`/students/${studentId}/exercise/${id}`)}
                />
              );
            } else if (mode === "professor") {
              return (
                <div style={{ display: "flex", gap: 8 }}>
                  <Button
                    label="Voir"
                    onClick={() => navigate(`/professors/${professorId}/exercise/${id}`)}
                  />
                  
                </div>
              );
            }
          }
        }
      ]}
      rows={exercices}
    />
  );
}
