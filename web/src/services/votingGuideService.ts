import { get, post } from './api'

export function getQuestions() {
    return get<unknown[]>('/voting-guide/questions')
}

export function submitAnswers(answers: Record<number, string>) {
    return post<unknown>('/voting-guide/results', answers)
}
