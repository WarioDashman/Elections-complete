export async function getAllMunicipalities() {
  await fetch("http://localhost:8081/elections/TK2023?folderName=TK2023-Partial", {
    method: "POST"
  });

  const response = await fetch("http://localhost:8081/municipalities");
  return response.json();
}
