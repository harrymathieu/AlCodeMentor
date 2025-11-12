import { TextArea, Button, Text } from '@react-ui-org/react-ui';
import { useState } from 'react';
import "../CSS/CreateExercises.css";
import { addPrompt, getExercisePrompts } from '../services/PromptService';
import { useParams } from 'react-router-dom';

export function CreateExercises() {
  const [prompt, setPrompt] = useState("");
  const [skeleton, setSkeleton] = useState("");
  const skeletonexample = "example() {\n  // code généré basé sur le prompt\n}\n  ";
  const titreexample = "Exemple d'exercice généré";
  const [exercice, setExercice] = useState("");
  const [loading, setLoading] = useState(false);
  const {id} = useParams();

  return (
    <>
      <h1>Créer un exercice avec LLM</h1>

      {/* rows + inline style for quick tweak; className for finer CSS control */}
      <TextArea
        size="large"
        placeholder="Prompt to generate exercise"
        label="Prompt"
        value={prompt}
        rows={12}
        style={{ minHeight: 260, width: "100%" }}
        className="create-exercise-textarea"
        onChange={(e) => setPrompt((e.target as HTMLTextAreaElement).value)}
      />

      <div style={{ marginTop: 12 }}>
        <Button
          color="dark"
          label={loading ? "⏳ Génération..." : "Générer"}
          disabled={loading}
          onClick={async () => {
            setLoading(true);
            try {
              const p = await addPrompt(prompt, id ? parseInt(id) : undefined);
              const exo = await getExercisePrompts(p.id);
              setExercice(exo.skeletonCode);
            } finally {
              setLoading(false);
            }
          }}
        />
      </div>

      {loading && (
        <Text style={{ marginTop: 8, fontWeight: "bold", color: "orange" }}>
          Patientez, génération en cours...
        </Text>
      )}
      
      <div style={{ marginTop: 12 }}>
      <Text style={{ marginTop: 16, fontWeight: 'bold' }}>Titre de l'exercice généré : {titreexample}</Text>
      </div>

      <TextArea
        size="large"
        placeholder="Generated exercise skeleton will appear here"
        label="Exercice généré"
        value={exercice}
        rows={12}
        style={{ minHeight: 260, width: "100%", marginTop: 16 }}
        className="create-exercise-textarea"
        readOnly
      />

      <Button style={{ marginTop: 12 }} color="primary" label="Enregistrer l'exercice" onClick={() => {/* TODO */}} />

    </>
  );
}