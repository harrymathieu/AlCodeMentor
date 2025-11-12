import { Editor } from "@monaco-editor/react";
import { getExerciceById } from "../services/ExerciseService";
import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import type { Exercice } from "../types/Exercice";
import { Tabs, TabsItem, Button } from "@react-ui-org/react-ui";


export function ProfessorCheckExercice() {
  const { id } = useParams();
  const [exercice, setExercice] = useState<Exercice | null>(null);
  const professorId = localStorage.getItem("professorId");
  const [activeTab, setActiveTab] = useState<"details" | "submissions">("details");

  useEffect(() => {
    const fetchExercice = async () => {
      const data = await getExerciceById(Number(id));
      setExercice(data);
    };
    fetchExercice();
  }, [id]);

  return (
    <div style={{ padding: 20 }}>
      {!exercice && <div>Chargement…</div>}
      {exercice && (
        <>
          <Tabs>
            <TabsItem label="Détails de l'exercice" onClick={() => setActiveTab("details")} />
            <TabsItem label="Soumissions des étudiants" onClick={() => setActiveTab("submissions")} />
            <TabsItem label="Retour" onClick={() => window.history.back()} />
          </Tabs>
          {activeTab === "details" && (
            <>
              <h1>{exercice.title}</h1>
              <p>{exercice.statement}</p>

                <h3>Code Squelette :</h3>
                <Editor
                    height="200px"
                    defaultLanguage="java"
                    value={exercice.skeletonCode}
                    options={{ readOnly: true }}
                />
                <h3>Solution Attendue :</h3>
                <Editor
                    height="200px"
                    defaultLanguage="java"
                    value={exercice.solutionExample}
                    options={{ readOnly: true }}
                />
        </>
          )}
          {activeTab === "submissions" && (
            <div>
              {/* Ici, vous pouvez ajouter la logique pour afficher les soumissions des étudiants */}
              <p>Liste des soumissions des étudiants pour cet exercice.</p>
            </div>
          )}
        </>
      )}
    </div>
  );
}