const API_URL = "http://localhost:8080/submissions";


export async function submitCode(studentId: number, exerciseId: number, code: string) {
  const response = await fetch(API_URL, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      studentId,
      exerciseId,
      codeSubmit: code
    })
  });

  if (!response.ok) {
    throw new Error("Failed to submit code");
  }

  return response.json();
}
