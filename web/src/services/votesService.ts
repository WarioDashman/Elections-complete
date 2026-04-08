const BASE_URL = "http://localhost:8081";

export async function getAllVotes(electionId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/elections/${electionId}/votes/votes`);
  return response.json();
}

export async function getVotesByConstituency(electionId: string, constituencyId: string) {
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=TK2023-Partial`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/elections/${electionId}/votes/constituencies/${constituencyId}/votes`);
  return response.json();
}
