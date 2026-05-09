import type { NewsArticle } from '@/types'
import api from './api'

export const getLatestNews = () =>
    api.get<NewsArticle[]>('/news').then((r) => r.data)
