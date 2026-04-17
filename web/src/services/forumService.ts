import type { Forum } from '@/types'
import { get, post, put, del } from './api'
export function getAllForums() {
    return get<Forum[]>('/forums')
}

export function getForumById(id: string) {
    return get<Forum>(`/forums/${id}`)
}

export function createForum(title: string, description: string, userName: string) {
    return post<Forum>('/forums', { title, description, userName })
}
