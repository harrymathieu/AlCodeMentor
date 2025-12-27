// src/pages/StudentPage.tsx
import { useNavigate, useParams } from "react-router-dom";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import { useState } from "react";
import "../CSS/StudentPage.css"; // N'oublie pas l'import !

import { StudentExercisesTab } from "../components/StudentExercicesTab";
import { ProfileTab } from "../components/StudentProfile";
import { SubmissionList } from "../components/SubmissionList";

export function StudentPage() {
  // Onglet par défaut
  const [active, setActive] = useState<"Exercices" | "Accueil" | "Mon profil" | "Submissions">("Exercices");
  const navigate = useNavigate();
  const { id } = useParams();

  return (
    <div className="student-page-container">
      {/* En-tête de la page */}
      <div className="student-header">
        <div>
          <h1 className="student-title">Espace Étudiant</h1>
          <p className="student-subtitle">Gérez vos exercices et suivez votre progression</p>
        </div>
      </div>

      {/* Barre d'onglets */}
      <Tabs>
        <TabsItem 
          label="Exercices" 
          active={active === "Exercices"}
          onClick={() => setActive("Exercices")} 
        />
        <TabsItem 
          label="Mes Soumissions" 
          active={active === "Submissions"}
          onClick={() => setActive("Submissions")} 
        />
        <TabsItem 
          label="Mon profil" 
          active={active === "Mon profil"}
          onClick={() => setActive("Mon profil")} 
        />
        <TabsItem 
          label="Déconnexion" 
          onClick={() => navigate("/")} 
        />
      </Tabs>

      {/* Zone de contenu dynamique */}
      <div className="student-content-area">
        
        {active === "Exercices" && (
          <div className="student-card">
            <h2 className="section-heading">Exercices disponibles</h2>
            <StudentExercisesTab />
          </div>
        )}

        {active === "Mon profil" && (
          <div className="student-card">
            <h2 className="section-heading">Mon Profil</h2>
            <ProfileTab paramId={id} />
          </div>
        )}

        {active === "Submissions" && (
          <div className="student-card">
            <h2 className="section-heading">Historique des soumissions</h2>
            <SubmissionList mode="student" />
          </div>
        )}

      </div>
    </div>
  );
}