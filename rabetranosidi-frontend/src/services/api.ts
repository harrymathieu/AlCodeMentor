const API_URL = "http://localhost:8080"; // ton serveur Quarkus

export async function getStudents() {
  const res = await fetch(`${API_URL}/students`);
  return res.json();
}

export async function addStudent(nom: string, prenom: string) {
  const res = await fetch(`${API_URL}/students`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nom, prenom })
  });
  return res.json();
}
