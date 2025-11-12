// src/pages/StudentPage.tsx
import { useNavigate, useParams } from "react-router-dom";
import { StudentList } from "../components/StudentList";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import { use, useEffect, useState } from "react";

import { StudentExercisesTab } from "../components/StudentExercicesTab";
import { ProfileTab } from "../components/StudentProfile";
import { getSubmission, getSubmissions } from "../services/SubmissionService";


export function StudentPage() {
  const [active, setActive] = useState<"Exercices" | "Professeurs" | "Niveaux" | "Accueil" | "Étudiants" | "Mon profil" | "Submissions">("Exercices"); // onglet par défaut
  const navigate = useNavigate();
  const { id } = useParams();
  const [submissions, setSubmissions] = useState<any[]>([]);
  const studentId = localStorage.getItem("studentId");

  useEffect(() => {
    if (studentId) {
      getSubmissions().then(setSubmissions);
    }
  }, [studentId]);

  return (
    <div className="p-4">
      <h1>Bienvenue</h1>

      <Tabs>
        <TabsItem label="Exercices" onClick={() => setActive("Exercices")} />
        <TabsItem label="Professeurs" onClick={() => setActive("Professeurs")} />
        <TabsItem label="Niveaux" onClick={() => setActive("Niveaux")} />
        <TabsItem label="Accueil" onClick={() => navigate("/")} />
        <TabsItem label="Étudiants" onClick={() => setActive("Étudiants")} />
        <TabsItem label="Mon profil" onClick={() => setActive("Mon profil")} />
        <TabsItem label="Submissions" onClick={() => setActive("Submissions")} />
      </Tabs>

      {/* contenu sous les onglets */}
      {active === "Exercices" && (
        <StudentExercisesTab />
      )}

      {active === "Professeurs" && (
        <div style={{ marginTop: 12 }}>
          {/* Professeurs : list / recherche / actions */}
        </div>
      )}

      {active === "Étudiants" && (
        <div style={{ marginTop: 12 }}>
          <StudentList />
        </div>
      )}

      {active === "Mon profil" && <ProfileTab paramId={id} />}

      {active === "Submissions" && (
        <div style={{ marginTop: 12 }}>
          <ul>
            {submissions.map((s) => (
              <li key={s.id}>
                Submission ID: {s.id}, Student ID: {s.studentId}, Exercise ID: {s.exerciseId}
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
    
  );
}
