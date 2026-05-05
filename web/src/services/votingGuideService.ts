import api from './api'

export const getQuestions = () =>
    api.get<unknown[]>('/voting-guide/questions').then((r) => r.data)

export const submitAnswers = (answers: Record<number, string>) =>
    api.post<unknown>('/voting-guide/results', answers).then((r) => r.data)
