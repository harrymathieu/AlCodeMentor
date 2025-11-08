import {SelectField, Button } from "@react-ui-org/react-ui";
import { getProfessors } from "../services/professorService";
import { getExercices } from "../services/ExerciseService";
import type { Professor } from "../types/Professor";
import { useEffect, useState } from "react";

export function ExerciseToolbar({
    professor,
    setProfessor,
    level,
    setLevel
}: {
    professor?: Professor;
    setProfessor: (s?: Professor) => void;
    level?: string;
    setLevel: (s?: string) => void; 
}) {
    const [profOptions, setProfOptions] = useState<{label:string,value:number}[]>([]);

    useEffect(() => {
        (async () => {
        const profs = await getProfessors();
        setProfOptions(profs.map(p => ({
            label: `${p.firstname} ${p.lastname}`,
            value: p.id!
        })));
        })();
    }, []);

   //const filterexo = {professorid: professor?.id, level: level};

  return (
    <div style={{ display: "flex", gap: 12, alignItems: "center", marginTop: 16, marginBottom: 12 }}>
        <SelectField
            placeholder="Professeur"
            value={professor}
            onChange={(e) => {
            const selectedId = Number((e.target as HTMLSelectElement).value);
            const selectedProf = profOptions.find(p => p.value === selectedId);
            if (selectedProf) {
                setProfessor({ id: selectedId, firstname: selectedProf.label.split(" ")[0], lastname: selectedProf.label.split(" ")[1] } as Professor);
            } else setProfessor(undefined);
            }}
            options={[{label:"Tous",value:"" as any}, ...profOptions]}
            />
            
        <SelectField
            placeholder="Niveau"
            value={level}
            onChange={e => setLevel((e.target as HTMLSelectElement).value || undefined)}
            options={[
                { label: "L1", value: "L1" },
                { label: "L2", value: "L2" },
                { label: "L3", value: "L3" },
                { label: "M1", value: "M1" }
            ]}
        />

        

        <Button 
            color="dark"
            label="Filtrer"
            onClick={() => {
                
            }} 
        />
    </div>
  );
}