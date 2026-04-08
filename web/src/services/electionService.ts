const BASE_URL = "http://localhost:8081";

export async function getAllElections() {
  const response = await fetch(`${BASE_URL}/elections`);
  return response.json();
}

export async function getElection(electionId: string) {
  const response = await fetch(`${BASE_URL}/elections/${electionId}`);
  return response.json();
}

export async function loadElection(electionId: string, folderName?: string) {
  const url = folderName
    ? `${BASE_URL}/elections/${electionId}?folderName=${folderName}`
    : `${BASE_URL}/elections/${electionId}`;

  const response = await fetch(url, { method: "POST" });
  return response.json();
}
