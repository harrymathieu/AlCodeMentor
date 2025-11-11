import { useState } from "react";
import type { Professor } from "../types/Professor";
import { ExerciceList } from "./ExerciceList";
import { ExerciseToolbar } from "./ExerciseToolbar";

export function StudentExercisesTab() {
  const [professor, setProfessor] = useState<Professor | undefined>();
  const [difficulty, setDifficulty] = useState<string | undefined>();

  return (
    <div style={{ padding: 20 }}>
      <ExerciseToolbar 
        professor={professor}
        setProfessor={setProfessor}
        level={difficulty}
        setLevel={setDifficulty}
      />
      

      <ExerciceList professorId={professor?.id} difficulty={difficulty} mode="student" />
    </div>
  );
}
