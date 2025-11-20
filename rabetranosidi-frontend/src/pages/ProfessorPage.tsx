import { useEffect, useState } from "react";
import { Tabs, TabsItem, Button } from "@react-ui-org/react-ui";
import { StudentList } from "../components/StudentList";
import { StudentToolbar } from "../components/StudentToolbar";
import { ExerciceList } from "../components/ExerciceList";
import { useNavigate, useParams } from "react-router-dom";
import type { Professor } from "../types/Professor";
import { ExerciseToolbar } from "../components/ExerciseToolbar";
import { getProfessor } from "../services/professorService";

export function ProfessorPage() {
  const navigate = useNavigate();
  const [active, setActive] = useState<"exercises" | "create" | "submissions" | "students">("exercises");
  const [showStudents, setShowStudents] = useState(false);
  const [queryStudents, setQueryStudents] = useState("");
  const [levelStudents, setLevelStudents] = useState<string | undefined>(undefined);

  const [professor, setProfessor] = useState<Professor | undefined>();
  const [difficulty, setDifficulty] = useState<string | undefined>();

  const { id: profId } = useParams();

  const professorId = localStorage.getItem("professorId");

  useEffect(() => {
    if (professorId) {
      setActive("exercises");
      (async () => {
        const loadedProfessor = await getProfessor(Number(profId));
        setProfessor(loadedProfessor);
      })();
    }
  }, [profId]);

  return (
    <div className="p-4">
      <h1>Bienvenue dans l'espace professeur</h1>

      <Tabs>
        <TabsItem label="Mes exercices" onClick={() => setActive("exercises")} />
        <TabsItem label="Créer" onClick={() => setActive("create")} />
        <TabsItem label="Soumissions" onClick={() => setActive("submissions")} />
        <TabsItem label="Étudiants" onClick={() => setActive("students")} />
      </Tabs>

      <div style={{ marginTop: 16 }}>

        {active === "exercises" && (
          <div>
            {/* remplacer par ton <ExerciseList /> */}
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <h2>Mes exercices</h2>
              
            </div>
            <div style={{ marginTop: 12 }}>
              
              {professor && (
                <>
                  <ExerciseToolbar
                    professor={professor}
                    setProfessor={setProfessor}
                    level={difficulty}
                    setLevel={setDifficulty}
                  />
                  <ExerciceList
                    professorId={professor?.id}
                    difficulty={difficulty}
                    mode="professor"
                  />
                </>
              )}
              
              
            </div>
          </div>
        )}

        {active === "create" && (
          <div>
            <h2>Créer un exercice</h2>
            <Button color="dark" label="Nouveau" onClick={() => navigate("create")} />
          </div>
        )}

        {active === "submissions" && (
          <div>
            <h2>Soumissions</h2>
            <p>Files des soumissions récentes — possibilité d'ouvrir une soumission pour corriger.</p>
          </div>
        )}

        {active === "students" && (
          <div>
            <h2>Groupes / Étudiants</h2>

            <div style={{ display: "flex", gap: 8, marginBottom: 12 }}>
              <Button
                color="dark"
                label={showStudents ? "Masquer la liste" : "Afficher les étudiants"}
                onClick={() => setShowStudents(s => !s)}
              />
            </div>

            {showStudents && (
              <>
                <StudentToolbar
                  query={queryStudents}
                  setQuery={setQueryStudents}
                  level={levelStudents}
                  setLevel={setLevelStudents}
                  onAdd={() => {/* TODO: action rapide d'ajout si besoin */}}
                />

                <div style={{ marginTop: 12 }}>
                  <StudentList />
                </div>
              </>
            )}
          </div>
        )}
        
      </div>
    </div>
  );
}