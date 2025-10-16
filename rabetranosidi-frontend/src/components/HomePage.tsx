import { useState } from "react";
import { addStudent } from "../services/api";

export function HomePage() {
  const [role, setRole] = useState<"student" | "professor">("student");
  const [lastname, setLastname] = useState("");
  const [firstname, setFirstname] = useState("");

  const handleSubmit = async () => {
    if (role === "student") {
      await addStudent(lastname, firstname);
    }
    alert(`${role} ajouté !`);
  };

  return (
    <div>
    hello
      <h1>Bienvenue</h1>
      <select value={role} onChange={e => setRole(e.target.value as any)}>
        <option value="student">Étudiant</option>
        <option value="professor">Professeur</option>
      </select>
      <input placeholder="Nom" value={lastname} onChange={e => setLastname(e.target.value)} />
      <input placeholder="Prénom" value={firstname} onChange={e => setFirstname(e.target.value)} />
      <button onClick={handleSubmit}>Valider</button>
    </div>
  );
}
