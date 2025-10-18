import type { Professor } from "../types/professor";

const API_URL = "http://localhost:8080/professors"; // ton serveur Quarkus


export async function addProfessor(professor :Omit<Professor, "id">) : Promise<Professor>{
  const res = await fetch(`${API_URL}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(professor)
  });
  if(!res) throw new Error("Erreur de chargement des professeurs");
  return res.json();
}