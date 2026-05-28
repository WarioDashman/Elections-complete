import type { Account } from './account.types'

export interface Reply {
    id: number
    forumId: number
    parentReplyId: number | null
    author: Account
    content: string
    dateCreated: string
    dateUpdated: string | null
    likeCount: number
    likedByMe: boolean
}

export interface ReplyRequest {
    forumId: number | string
    content: string
    parentReplyId?: number | null
}
