export interface Forum {
    id: number
    title: string
    description: string
    type: string
    electionId: string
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
  electionId?: string
  listPosition?: number
  partyName?: string
  initials?: string
  firstName?: string
  lastName?: string
  gender?: string
  locality?: string
  elected?: boolean
  ranking?: number
  shortCode?: string
  nationalVotes?: number
}

export interface CandidateDetail extends Candidate {
  description?: string | null
  birthDate?: string | null
  birthPlace?: string | null
  nationality?: string | null
  wikidataParty?: string | null
  partyStartYear?: string | null
  occupations?: string[]
  positionsHeld?: string[]
  imageUrl?: string | null
  wikipediaTitle?: string | null
  educatedAt?: string[]
  twitterHandle?: string | null
  notableWorks?: string[]
  awards?: string[]
  spouse?: string | null
  languages?: string[]
  religion?: string | null
  ethnicity?: string | null
  height?: string | null
  nickname?: string | null
}

export interface Party {
  id: number
  name: string
  affiliationId?: number
  electionId?: string
  elected?: boolean
  logoUrl?: string | null
  websiteUrl?: string | null
  description?: string | null
  ideologies?: string[]
  politicalPosition?: string | null
  foundingYear?: number | null
  leader?: string | null
  headquarters?: string | null
}
