import type { Reply } from "@/types"
import api from "./api"

export interface ReplyRequest {
    forumId: number | string
    content: string
}

export const getAllRepliesByForumId = (forumId: string) =>
    api.get<Reply[]>(`/replies/form/${forumId}`).then((r) => r.data)

export const getReplyById = (id: string) =>
    api.get<Reply>(`/replies/${id}`).then((r) => r.data)

export const createReply = (data: ReplyRequest) =>
    api.post<Reply>('/replies', data).then((r) => r.data)

export const updateReply = (id: string, data: ReplyRequest) =>
    api.put<Reply>(`/replies/${id}`, data).then((r) => r.data)

export const deleteReply = (id: string) =>
    api.delete<Reply>(`/replies/${id}`).then((r) => r.data)

export const toggleReplyLike = (id: string) =>
    api.post<{ likeCount: number; liked: boolean }>(`/replies/${id}/like`).then((r) => r.data)

