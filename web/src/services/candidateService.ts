const BASE_URL = "http://localhost:8081";

function getFolderNameForElection(electionId: string): string {
  const folderMap: Record<string, string> = {
    TK2021: "TK2021",
    TK2023: "TK2023-Partial",
    TK2025: "TK2025",
  };
  return folderMap[electionId] || electionId;
}

export async function getCandidatesByParty(electionId: string, partyId: string) {
  const folderName = getFolderNameForElection(electionId);
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=${folderName}`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/elections/${electionId}/parties/${partyId}/candidates`);
  return response.json();
}
