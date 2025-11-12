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
  const [active, setActive] = useState<"dashboard" | "exercises" | "create" | "submissions" | "students" | "analytics" | "settings">("dashboard");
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
        <TabsItem label="Dashboard" onClick={() => setActive("dashboard")} />
        <TabsItem label="Mes exercices" onClick={() => setActive("exercises")} />
        <TabsItem label="Créer" onClick={() => setActive("create")} />
        <TabsItem label="Soumissions" onClick={() => setActive("submissions")} />
        <TabsItem label="Étudiants" onClick={() => setActive("students")} />
        <TabsItem label="Analytique" onClick={() => setActive("analytics")} />
        <TabsItem label="Paramètres" onClick={() => setActive("settings")} />
      </Tabs>

      <div style={{ marginTop: 16 }}>
        {active === "dashboard" && (
          <div>
            {/* résumé rapide : cartes statistiques, tâches en attente */}
            <div style={{ display: "flex", gap: 12 }}>
              <div style={{ padding: 12, border: "1px solid #eee", borderRadius: 8 }}>Exercices publiés: <strong>12</strong></div>
              <div style={{ padding: 12, border: "1px solid #eee", borderRadius: 8 }}>Soumissions à corriger: <strong>5</strong></div>
              <div style={{ padding: 12, border: "1px solid #eee", borderRadius: 8 }}>Taux moyen: <strong>78%</strong></div>
            </div>
          </div>
        )}

        {active === "exercises" && (
          <div>
            {/* remplacer par ton <ExerciseList /> */}
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
              <h2>Mes exercices</h2>
              <Button color="dark" label="Nouveau" onClick={() => navigate("create")} />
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
                  {/* Liste filtrée */}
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
            {/* TODO: PersonForm / ExerciseForm + option génération LLM */}
            <p>Formulaire de création (titre, consigne, tests). Option : "Générer avec LLM".</p>
          </div>
        )}

        {active === "submissions" && (
          <div>
            <h2>Soumissions</h2>
            {/* TODO: SubmissionReview component pour exécuter tests et laisser feedback */}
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
              <Button color="light" label="Créer un étudiant" onClick={() => {/* TODO: ouvrir formulaire */}} />
              <Button color="light" label="Importer CSV" onClick={() => {/* TODO: importer */}} />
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
                  <StudentList filter={{ query: queryStudents, level: levelStudents }} />
                </div>
              </>
            )}
          </div>
        )}

        {active === "analytics" && (
          <div>
            <h2>Analytique</h2>
            {/* TODO: graphiques, succès par exo / étudiant */}
            <p>Courbes et tableaux de performance.</p>
          </div>
        )}

        {active === "settings" && (
          <div>
            <h2>Paramètres</h2>
            <p>Préférences du prof, configuration LLM, webhooks, etc.</p>
          </div>
        )}
      </div>
    </div>
  );
}