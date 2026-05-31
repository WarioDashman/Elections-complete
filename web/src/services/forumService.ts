import type { Forum, ForumPage, ForumRequest } from '@/types'
import api from './api'

export interface ForumParams {
    search?: string
    type?: string
    authorId?: string
    electionId?: string
    sort?: string
    page?: number
    size?: number
}

export const getAllForums = () =>
    api.get<ForumPage>('/forums', { params: { size: 1000 } }).then((r) => r.data.content)

export const getForumsPaged = (params: ForumParams = {}) =>
    api.get<ForumPage>('/forums', { params }).then((r) => r.data)

export const getForumById = (id: string) =>
    api.get<Forum>(`/forums/${id}`).then((r) => r.data)

export const createForum = (data: ForumRequest) =>
    api.post<Forum>('/forums', data).then((r) => r.data)

export const updateForum = (id: string, data: ForumRequest) =>
    api.put<Forum>(`/forums/${id}`, data).then((r) => r.data)

export const deleteForum = (id: string) =>
    api.delete<Forum>(`/forums/${id}`).then((r) => r.data)

export const toggleForumLike = (id: string) =>
    api.post<{ likeCount: number; liked: boolean }>(`/forums/${id}/like`).then((r) => r.data)
