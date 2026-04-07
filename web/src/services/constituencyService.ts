export async function getAllConstituencies() {
  await fetch("http://localhost:8081/elections/TK2023?folderName=TK2023-Partial", {
    method: "POST"
  });

  const response = await fetch("http://localhost:8081/constituencies");
  return response.json();
}
