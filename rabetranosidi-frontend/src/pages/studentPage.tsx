// src/pages/StudentPage.tsx
import { useNavigate } from "react-router-dom";
import { StudentList } from "../components/StudentList";
import { Tabs, TabsItem, TextField, Button, SelectField } from "@react-ui-org/react-ui";
import { useState } from "react";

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
      
      {/* toolbar : recherche / filtres / ajout */}
      <div style={{ display: "flex", gap: 12, alignItems: "center", marginTop: 16, marginBottom: 12 }}>
        <TextField
          placeholder="Rechercher par nom ou prénom..."
          value={query}
          onChange={e => setQuery((e.target as HTMLInputElement).value)}
          style={{ minWidth: 320 }}
        />
        
        <SelectField
          placeholder="Niveau"
          value={level}
          onChange={e => setLevel((e.target as HTMLSelectElement).value || undefined)}
          options={[
            { label: "Tous", value: "" },
            { label: "M1", value: "M1" },
            { label: "M2", value: "M2" }
          ]}
        />
        
        <Button color="dark" label="Ajouter" onClick={() => navigate("/home")} />
      </div>
      
      {/* transmet le filtre à StudentList — adapte StudentList pour accepter props.filter si nécessaire */}
      <StudentList filter={{ query, level }} />
    </div>
  );
}
