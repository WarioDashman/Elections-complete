import api from './api'

export interface NewsArticle {
    title: string
    url: string
    summary: string | null
    imageUrl: string | null
    publishedAt: string | null
    source: string
}

export const getLatestNews = () =>
    api.get<NewsArticle[]>('/news').then((r) => r.data)
