const API_URL = "http://localhost:8080"; // ton serveur Quarkus

export async function getEtudiants() {
  const res = await fetch(`${API_URL}/etudiants`);
  return res.json();
}

export async function addEtudiant(nom: string, prenom: string) {
  const res = await fetch(`${API_URL}/etudiants`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nom, prenom })
  });
  return res.json();
}
