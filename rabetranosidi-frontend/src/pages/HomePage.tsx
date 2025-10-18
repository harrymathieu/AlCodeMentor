// src/pages/HomePage.tsx
import { useState } from "react";
import { addStudent } from "../services/studentService";
import { addProfessor } from "../services/professorService";
import { type Student } from "../types/student";
import { type Professor } from "../types/professor";
import { useNavigate } from "react-router-dom";

export function HomePage() {
  const [firstname, setFirstname] = useState("");
  const [lastname, setLastname] = useState("");
  const [role, setRole] = useState<"student" | "professor">("student");
  const navigate = useNavigate();

  const handleSubmit = async () => {
    if (role === "student") {
      const newStudent: Omit<Student, "id"> = { firstname, lastname };
      await addStudent(newStudent);
      alert("Étudiant ajouté !");
      navigate("/student");
    } else {
      const newProf: Omit<Professor, "id"> = { firstname, lastname };
      await addProfessor(newProf);
      alert("Professeur ajouté !");
    }

    setFirstname("");
    setLastname("");
  };

  return (
    <div className="p-4">
      <h1>Accueil</h1>

      <label>
        Rôle :
        <select value={role} onChange={e => setRole(e.target.value as any)}>
          <option value="student">Étudiant</option>
          <option value="professor">Professeur</option>
        </select>
      </label>

      <input
        placeholder="Prénom"
        value={firstname}
        onChange={e => setFirstname(e.target.value)}
      />
      <input
        placeholder="Nom"
        value={lastname}
        onChange={e => setLastname(e.target.value)}
      />

      <button onClick={handleSubmit}>Ajouter</button>
    </div>
  );
}
