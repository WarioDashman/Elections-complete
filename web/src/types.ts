export interface Forum {
    id: number
    title: string
    description: string
    type: string
    author: Account
    dateCreated: string
    replyCount: number
    viewCount: number
    likeCount: number
    likedByMe: boolean
}

export interface Reply {
    id: number
    forumId: number
    author: Account
    content: string
    dateCreated: string
    dateUpdated: string | null
    likeCount: number
    likedByMe: boolean
}

export enum Role {
    USER = 'USER',
    ADMIN = 'ADMIN',
    DEV = 'DEV',
}

export interface Account {
    id: string
    name: string
    email: string
    role: Role
}

export interface Candidate {
    id: number
    firstName: string
    lastName: string
    elected: boolean
    nationalVotes: number
}

export interface Party {
    id: number
    name: string
    abbreviation: string
}

export interface Constituency {
    id: number
    name: string
    cast: number | null
    totalCounted: number | null
    invalidVotes: number | null
    blankVotes: number | null
}

export interface Municipality {
    id: number
    name: string
    totalCounted: number | null
    invalidVotes: number | null
    blankVotes: number | null
}
