const BASE_URL = "http://localhost:8081";

export async function getAllParties(electionId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/parties/${electionId}`);
  return response.json();
}

export async function getParty(electionId: string, partyId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/parties/${electionId}/${partyId}`);
  return response.json();
}
