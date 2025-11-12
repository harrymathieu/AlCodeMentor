// src/pages/HomePage.tsx
import { useEffect, useState } from "react";
import { addStudent } from "../services/studentService";
import { addProfessor } from "../services/professorService";
import { type Student } from "../types/Student";
import { type Professor } from "../types/Professor";
import { useNavigate } from "react-router-dom";
import { Button, SelectField, TextField } from "@react-ui-org/react-ui";



export function HomePage() {
  const [firstname, setFirstname] = useState("");
  const [lastname, setLastname] = useState("");
  const [role, setRole] = useState<"student" | "professor">("student");
  const [noneSelected, setNS] = useState(false);
  const navigate = useNavigate();

  // active noneSelected quand les deux champs sont non vides
  useEffect(() => {
    setNS(firstname.trim() !== "" && lastname.trim() !== "");
  }, [firstname, lastname]);

  const handleSubmit = async () => {
    if (!noneSelected) return;
    if (role === "student") {
      const newStudent: Omit<Student, "id"> = { firstname, lastname };
      const created = await addStudent(newStudent); // doit renvoyer l'objet créé avec id
      localStorage.setItem("studentId", created.id.toString());
      navigate(`/students/${created.id}`);
    } else {
      const newProf: Omit<Professor, "id"> = { firstname, lastname };
      const created = await addProfessor(newProf); // doit renvoyer l'objet créé avec id
      localStorage.setItem("professorId", created.id.toString());
      navigate(`/professors/${created.id}`);
    }

    setFirstname("");
    setLastname("");
  };

  return (
    <div className="p-4">
      <h1>Accueil</h1>

      <SelectField
        label = "Rôle"
        value = {role}
        onChange = {(e) => setRole(e.target.value as "student" | "professor")}
        options= {[
          {label: "Étudiant", value: "student"},
          {label: "Professeur", value: "professor"}
        ]}
      />

      <TextField
        placeholder="Prénom"
        value={firstname}
        onChange={e => setFirstname((e.target as HTMLInputElement).value)}
        required
      />
      <TextField
        placeholder="Nom"
        value={lastname}
        onChange={e => setLastname((e.target as HTMLInputElement).value)}
        required
      />

      <Button 
        color = "dark"
        label = "Ajouter"
        onClick={handleSubmit}
        disabled={!noneSelected}>       
      </Button>

      
    </div>
  );
}
