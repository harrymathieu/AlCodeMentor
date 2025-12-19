import { useEffect, useState } from "react";
import { Tabs, TabsItem, Button } from "@react-ui-org/react-ui";
import { StudentList } from "../components/StudentList";
import { StudentToolbar } from "../components/StudentToolbar";
import { ExerciceList } from "../components/ExerciceList";
import { useNavigate, useParams } from "react-router-dom";
import type { Professor } from "../types/Professor";
import { ExerciseToolbar } from "../components/ExerciseToolbar";
import { getProfessor } from "../services/professorService";

// Import du CSS
import "../CSS/ProfessorPage.css"; 

export function ProfessorPage() {
  const navigate = useNavigate();
  
  // États de navigation et données
  const [active, setActive] = useState<"exercises" | "create" | "submissions" | "students">("exercises");
  
  // États de filtrage
  const [queryStudents, setQueryStudents] = useState("");
  const [levelStudents, setLevelStudents] = useState<string | undefined>(undefined);
  const [difficulty, setDifficulty] = useState<string | undefined>();
  
  // Données Professeur
  const [professor, setProfessor] = useState<Professor | undefined>();
  const { id: profId } = useParams();
  const professorId = localStorage.getItem("professorId");

  useEffect(() => {
    if (professorId) {
      // On charge les données du prof
      (async () => {
        try {
          // Sécurisation si l'ID n'est pas un nombre valide
          if (profId && !isNaN(Number(profId))) {
            const loadedProfessor = await getProfessor(Number(profId));
            setProfessor(loadedProfessor);
          }
        } catch (e) {
          console.error("Erreur chargement prof", e);
        }
      })();
    }
  }, [profId, professorId]);

  return (
    <div className="prof-page-container">
      
      {/* En-tête Global */}
      <header className="prof-header">
        <h1 className="prof-title">Espace Professeur</h1>
        <p className="prof-subtitle">
          {professor ? `Bonjour, ${professor.firstname} ${professor.lastname}` : "Chargement..."}
        </p>
      </header>

      {/* Navigation par Onglets */}
      <Tabs>
        <TabsItem label="📚 Mes exercices" active={active === "exercises"} onClick={() => setActive("exercises")} />
        <TabsItem label="➕ Créer" active={active === "create"} onClick={() => setActive("create")} />
        <TabsItem label="📝 Soumissions" active={active === "submissions"} onClick={() => setActive("submissions")} />
        <TabsItem label="🎓 Étudiants" active={active === "students"} onClick={() => setActive("students")} />
      </Tabs>

      {/* Zone de Contenu Dynamique */}
      <div className="prof-content-area">
        
        {/* === ONGLET EXERCICES === */}
        {active === "exercises" && (
          <div className="prof-card">
            <div className="section-header">
              <h2 className="section-title">Gestion des Exercices</h2>
              <Button label="Nouvel Exercice" color="primary" onClick={() => navigate("create")} />
            </div>

            {professor && (
              <>
                <div className="toolbar-wrapper">
                  <ExerciseToolbar
                    professor={professor}
                    setProfessor={setProfessor}
                    level={difficulty}
                    setLevel={setDifficulty}
                  />
                </div>
                <ExerciceList
                  professorId={professor?.id}
                  difficulty={difficulty}
                  mode="professor"
                />
              </>
            )}
          </div>
        )}

        {/* === ONGLET CRÉER (Redirection ou Info) === */}
        {active === "create" && (
          <div className="prof-card empty-state-card">
            <h2>Création de contenu</h2>
            <p className="empty-text">
              Utilisez notre assistant IA pour générer de nouveaux exercices rapidement.
            </p>
            <Button size="large" color="primary" label="Lancer l'éditeur d'exercice" onClick={() => navigate("create")} />
          </div>
        )}

        {/* === ONGLET SOUMISSIONS === */}
        {active === "submissions" && (
          <div className="prof-card">
            <div className="section-header">
              <h2 className="section-title">Dernières soumissions</h2>
            </div>
            <p style={{ color: "#6b7280", fontStyle: "italic" }}>
              [Tableau des soumissions à venir ici...]
            </p>
          </div>
        )}

        {/* === ONGLET ÉTUDIANTS === */}
        {active === "students" && (
          <div className="prof-card">
            <div className="section-header">
              <h2 className="section-title">Annuaire des Étudiants</h2>
            </div>

            <div className="toolbar-wrapper">
              <StudentToolbar
                query={queryStudents}
                setQuery={setQueryStudents}
                level={levelStudents}
                setLevel={setLevelStudents}
                onAdd={() => console.log("Ajouter étudiant")}
              />
            </div>

            <StudentList />
          </div>
        )}
        
      </div>
    </div>
  );
}