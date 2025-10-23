// src/pages/StudentPage.tsx
import { useNavigate } from "react-router-dom";
import { StudentList } from "../components/StudentList";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import { useState } from "react";
import { StudentToolbar } from "../components/StudentToolbar";

const page = "student";

export function StudentPage() {
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const [level, setLevel] = useState<string | undefined>(undefined);

  return (
    <div className="p-4">
      <h1>Bienvenue dans l'espace étudiant</h1>
      
      <Tabs>
      <TabsItem
        label="Exercices"
        onClick={() => navigate(`${page}/exercices`)}
      />

      <TabsItem
        label="Professeurs"
        onClick={() => navigate(`${page}/professeurs`)}
      />

      <TabsItem
        label="Niveaux"
        onClick={() => navigate(`${page}/niveaux`)}
      />

      <TabsItem
        label="Accueil"
        onClick={() => navigate(`/`)}
      />

      <TabsItem
        label="Etudiants"
        onClick={() => navigate(`/students`)}
      />


    </Tabs>
      
      <StudentToolbar
        query={query}
        setQuery={setQuery}
        level={level}
        setLevel={setLevel}
        onAdd={() => navigate("/home")}
      />
      
      {/* transmet le filtre à StudentList — adapte StudentList pour accepter props.filter si nécessaire */}
      <StudentList filter={{ query, level }} />
    </div>
  );
}
