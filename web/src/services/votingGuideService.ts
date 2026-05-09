import type { Question, PartyMatchResult } from '@/types'
import api from './api'

export const getQuestions = (): Promise<Question[]> =>
    api.get<Question[]>('/voting-guide/questions').then((r) => r.data)

export const submitAnswers = (answers: Record<number, string>): Promise<PartyMatchResult[]> =>
    api.post<PartyMatchResult[]>('/voting-guide/results', answers).then((r) => r.data)
