const API_URL = "http://localhost:8080"; // ton serveur Quarkus

export async function getStudents() {
  const res = await fetch(`${API_URL}/students`);
  return res.json();
}

export async function addStudent(lastname: string, firstname: string) {
  const res = await fetch(`${API_URL}/students`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ lastname, firstname })
  });
  return res.json();
}
