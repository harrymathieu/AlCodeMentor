import { useEffect, useState, type ChangeEvent } from "react";
import { addStudent } from "../services/studentService";
import { addProfessor } from "../services/professorService";
import { type Student } from "../types/Student";
import { type Professor } from "../types/Professor";
import { useNavigate } from "react-router-dom";
import { Button, SelectField, TextField, Text } from "@react-ui-org/react-ui";
import "../CSS/HomePage.css";

export function HomePage() {
  const [firstname, setFirstname] = useState("");
  const [lastname, setLastname] = useState("");
  const [role, setRole] = useState<"student" | "professor">("student");
  const [noneSelected, setNS] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    setNS(firstname.trim() !== "" && lastname.trim() !== "");
  }, [firstname, lastname]);

  const handleSubmit = async () => {
    if (!noneSelected) return;

    if (role === "student") {
      const newStudent: Omit<Student, "id"> = { firstname, lastname };
      const created = await addStudent(newStudent);
      localStorage.setItem("studentId", created.id.toString());
      navigate(`/students/${created.id}`);
    } else {
      const newProf: Omit<Professor, "id"> = { firstname, lastname };
      const created = await addProfessor(newProf);
      localStorage.setItem("professorId", created.id.toString());
      navigate(`/professors/${created.id}`);
    }

    setFirstname("");
    setLastname("");
  };

  return (
    <div className="home-root">
      <div className="home-card">
        <header className="home-header">
          <h1 className="home-title">AICodeMentor</h1>
          <Text className="home-subtitle">
            Choisissez votre rôle, entrez votre nom, et accédez à votre espace
            personnalisé.
          </Text>
        </header>

        <div className="home-role-row">
          <SelectField
            label="Rôle"
            value={role}
            onChange={(e: ChangeEvent<HTMLSelectElement>) =>
              setRole(e.target.value as "student" | "professor")
            }
            options={[
              { label: "Étudiant", value: "student" },
              { label: "Professeur", value: "professor" },
            ]}
          />
          <span className="home-role-hint">
            Vous êtes :{" "}
            <strong>
              {role === "student" ? "Étudiant / Étudiante" : "Professeur"}
            </strong>
          </span>
        </div>

        <div className="home-fields">
          <TextField
            label="Prénom"
            placeholder="Ex : Alice"
            value={firstname}
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              setFirstname(e.target.value)
            }
            required
          />
          <TextField
            label="Nom"
            placeholder="Ex : Dupont"
            value={lastname}
            onChange={(e: ChangeEvent<HTMLInputElement>) =>
              setLastname(e.target.value)
            }
            required
          />
        </div>

        <div className="home-footer">
          <Button
            color="dark"
            label={
              role === "student"
                ? "Accéder à l’espace étudiant"
                : "Accéder à l’espace professeur"
            }
            onClick={handleSubmit}
            disabled={!noneSelected}
          />
          {!noneSelected && (
            <Text className="home-helper">
              Renseignez votre prénom et votre nom pour continuer.
            </Text>
          )}
        </div>
      </div>
    </div>
  );
}
