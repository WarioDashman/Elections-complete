const BASE_URL = "http://localhost:8081";

function getFolderNameForElection(electionId: string): string {
  const folderMap: Record<string, string> = {
    TK2021: "TK2021",
    TK2023: "TK2023",
    TK2025: "TK2025",
  };
  return folderMap[electionId] || electionId;
}

export async function getAllParties(electionId: string) {
  const folderName = getFolderNameForElection(electionId);
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=${folderName}`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/parties/${electionId}`);
  return response.json();
}

export async function getParty(electionId: string, partyId: string) {
  const folderName = getFolderNameForElection(electionId);
  await fetch(`${BASE_URL}/elections/${electionId}?folderName=${folderName}`, {
    method: "POST"
  });

  const response = await fetch(`${BASE_URL}/parties/${electionId}/${partyId}`);
  return response.json();
}
