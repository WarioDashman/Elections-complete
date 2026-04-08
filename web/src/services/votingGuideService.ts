const BASE_URL = "http://localhost:8081";

export async function getQuestions() {
  const response = await fetch(`${BASE_URL}/voting-guide/questions`);
  return response.json();
}

export async function submitAnswers(answers: Record<number, string>) {
  const response = await fetch(`${BASE_URL}/voting-guide/results`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(answers)
  });
  return response.json();
}
