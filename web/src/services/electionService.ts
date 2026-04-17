import { get, post } from './api'

export function getAllElections() {
    return get<unknown[]>('/elections')
}

export function getElection(electionId: string) {
    return get<unknown>(`/elections/${electionId}`)
}

export function loadElection(electionId: string, folderName?: string) {
    const path = folderName
        ? `/elections/${electionId}?folderName=${folderName}`
        : `/elections/${electionId}`
    return post<unknown>(path)
}
