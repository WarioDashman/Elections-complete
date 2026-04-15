const BASE_URL = "http://localhost:8081";

export async function getAllCandidates(electionId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/elections/${electionId}/candidates`);
  return response.json();
}

export async function getCandidatesByParty(electionId: string, partyId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/elections/${electionId}/parties/${partyId}/candidates`);
  return response.json();
}
