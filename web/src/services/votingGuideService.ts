import type { Question, PartyMatchResult, PartyPositionDto } from '@/types'
import api from './api'

export const getQuestions = (): Promise<Question[]> =>
    api.get<Question[]>('/voting-guide/questions').then((r) => r.data)

export const getPartyPositions = (): Promise<PartyPositionDto[]> =>
    api.get<PartyPositionDto[]>('/voting-guide/party-positions').then((r) => r.data)

export const submitAnswers = (
    answers: Record<number, string>,
    weights: Record<number, number> = {}
): Promise<PartyMatchResult[]> =>
    api.post<PartyMatchResult[]>('/voting-guide/results', { answers, weights }).then((r) => r.data)
