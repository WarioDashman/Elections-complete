import api from './api'

export const getAllElections = () =>
    api.get<unknown[]>('/elections').then((r) => r.data)

export const getElection = (electionId: string) =>
    api.get<unknown>(`/elections/${electionId}`).then((r) => r.data)

export const loadElection = (electionId: string, folderName?: string) => {
    const path = folderName
        ? `/elections/${electionId}?folderName=${folderName}`
        : `/elections/${electionId}`
    return api.post<unknown>(path).then((r) => r.data)
}
