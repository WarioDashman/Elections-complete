import type { Forum } from '@/types'
import api from './api'

export interface ForumRequest {
    title: string
    description: string
    type: string
    electionId: string
}

export const getAllForums = () =>
    api.get<Forum[]>('/forums').then((r) => r.data)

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
