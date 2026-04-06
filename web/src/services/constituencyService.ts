export async function getAllConstituencies() {
  const response = await fetch("http://localhost:8081/constituencies");
  return response.json();
}
