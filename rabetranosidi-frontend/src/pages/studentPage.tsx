// src/pages/StudentPage.tsx
import { useNavigate, useParams } from "react-router-dom";
import { StudentList } from "../components/StudentList";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import { useState} from "react";

import { StudentExercisesTab } from "../components/StudentExercicesTab";
import { ProfileTab } from "../components/StudentProfile";
import { SubmissionList } from "../components/SubmissionList";


export function StudentPage() {
  const [active, setActive] = useState<"Exercices" | "Accueil" | "Étudiants" | "Mon profil" | "Submissions">("Exercices"); // onglet par défaut
  const navigate = useNavigate();
  const { id } = useParams();

  
  return (
    <div className="p-4">
      <h1>Bienvenue</h1>

      <Tabs>
        <TabsItem label="Exercices" onClick={() => { setActive("Exercices"); }} />
        <TabsItem label="Accueil" onClick={() => navigate("/")} />
        <TabsItem label="Étudiants" onClick={() => { setActive("Étudiants"); }} />
        <TabsItem label="Mon profil" onClick={() => { setActive("Mon profil"); }} />
        <TabsItem label="Soumissions" onClick={() => { setActive("Submissions"); }} />
      </Tabs>

      {active === "Exercices" && (
        <StudentExercisesTab />
      )}


      {active === "Étudiants" && (
        <div style={{ marginTop: 12 }}>
          <StudentList />
        </div>
      )}

      {active === "Mon profil" && <ProfileTab paramId={id} />}

      {active === "Submissions" && (
        <div style={{ marginTop: 12 }}>
          <h2>Mes Soumissions</h2>
          <SubmissionList mode="student" />
        </div>
      )}
    </div>
    
  );
}
