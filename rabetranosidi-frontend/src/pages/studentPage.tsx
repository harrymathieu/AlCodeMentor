// src/pages/StudentPage.tsx
import { useNavigate, useParams } from "react-router-dom";
import { StudentList } from "../components/StudentList";
import { Tabs, TabsItem } from "@react-ui-org/react-ui";
import { useEffect, useState } from "react";
import { StudentToolbar } from "../components/StudentToolbar";
import type { Student } from "../types/Student";
import { getStudent } from "../services/studentService";

const page = "/students";

export function StudentPage() {
  const [active, setActive] = useState<string>("Exercices"); // onglet par défaut
  const navigate = useNavigate();
  const { id } = useParams();
  const [query, setQuery] = useState("");
  const [level, setLevel] = useState<string | undefined>(undefined);
  
  const [me, setMe] = useState<Student | null>(null);
  useEffect(() => {
    const targetId = id ?? (JSON.parse(localStorage.getItem("currentUser") || "null")?.id);
    if (!targetId || active !== "Mon profil") return;

    let mounted = true;
    (async () => {
      try {
        const s = await getStudent(Number(targetId));
        if (mounted) setMe(s);
      } catch {
        if (mounted) setMe(null);
      }
    })();
    
    return () => { mounted = false; };
  }, [id, active]);

  
  useEffect(() => {
    if (id) setActive("Mon profil");
  }, [id]);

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
      </Tabs>

      {/* contenu sous les onglets */}
      {active === "Exercices" && (
        <>
          {/* toolbar spécifique aux exercices */}
          <div style={{ marginTop: 12 }}>
            <StudentToolbar
              query={query}
              setQuery={setQuery}
              level={level}
              setLevel={setLevel}
              onAdd={() => navigate("/home")}
            />
          </div>

          {/* liste des exercices */}
          <div style={{ marginTop: 12 }}>
            {/* <ExerciceList filter={{ difficulty: level, professorId: ... }} /> */}
          </div>
        </>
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

      {active === "Mon profil" && (
        <div style={{ marginTop: 16 }}>
          {me ? (
            <div>
              <h2>Mon profil</h2>
              <p>Prénom: {me.firstname}</p>
              <p>Nom: {me.lastname}</p>
              <p>ID: {me.id}</p>
            </div>
          ) : (
            <div>Chargement du profil…</div>
          )}
        </div>
      )}
    </div>
  );
}
