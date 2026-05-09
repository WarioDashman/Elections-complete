import type { Election } from '@/types'
import api from './api'

export const getAllElections = (): Promise<Election[]> =>
    api.get<Election[]>('/elections').then((r) => r.data)

export const getElection = (electionId: string): Promise<Election> =>
    api.get<Election>(`/elections/${electionId}`).then((r) => r.data)

export const loadElection = (electionId: string, folderName?: string): Promise<Election> => {
    const path = folderName
        ? `/elections/${electionId}?folderName=${folderName}`
        : `/elections/${electionId}`
    return api.post<Election>(path).then((r) => r.data)
}
