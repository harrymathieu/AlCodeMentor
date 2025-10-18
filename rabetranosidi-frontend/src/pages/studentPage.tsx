// src/pages/StudentPage.tsx
import { useNavigate } from "react-router-dom";
import { StudentList } from "../components/StudentList";

export function StudentPage() {
  const navigate = useNavigate();

  return (
    <div className="p-4">
      <h1>Liste des étudiants</h1>
      <StudentList />

      <button onClick={() => navigate("/")}>
        Retour à l'accueil
      </button>
    </div>
  );
}
