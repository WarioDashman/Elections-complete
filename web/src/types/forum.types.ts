import type { Account } from './account.types'

export interface Forum {
    id: number
    title: string
    description: string
    type: string
    electionId: string
    partyId?: number | null
    author: Account
    dateCreated: string
    replyCount: number
    viewCount: number
    likeCount: number
    likedByMe: boolean
}

export interface ForumPage {
    content: Forum[]
    page: number
    size: number
    totalElements: number
    totalPages: number
}

export interface ForumRequest {
    title: string
    description: string
    type: string
    electionId: string
    partyId?: number | null
}
