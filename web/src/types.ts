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

export interface ForumRequest {
    title: string
    description: string
    type: string
    electionId: string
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

export interface ReplyRequest {
    forumId: number | string
    content: string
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

export interface UpdateAccountRequest {
    name: string
    email: string
}

export interface ChangePasswordRequest {
    currentPassword: string
    newPassword: string
}

export interface ReportRequest {
    reason: string
    anonymous: boolean
}

export interface ReportResponse {
    id: number
    forumId: number | null
    replyId: number | null
    reporterName: string | null
    reason: string
    anonymous: boolean
    createdAt: string
}

export interface Debate {
    id: string
    title: string
    date: string
    time: string | null
    endTime: string | null
    location: string | null
    type: 'plenair' | 'commissie' | 'debat' | 'stemming' | 'vragenuur'
    tweedekamerUrl: string | null
}

export interface SavedReminder {
    id: string
    title: string
    date: string
    time: string | null
}

export interface NewsArticle {
    title: string
    url: string
    summary: string | null
    imageUrl: string | null
    publishedAt: string | null
    source: string
}

export interface Question {
    id: number
    text: string
    category: string
}

export interface PartyMatchResult {
    partyName: string
    matchPercentage: number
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
  historyText?: string | null
  wikipediaUrl?: string | null
}

export interface Election {
    id: string
    name: string
    electionDate: string
    electionCategory: string
    numberOfSeats: number | null
    preferenceThreshold: number | null
    nationalCast: number | null
    nationalTotalCounted: number | null
    nationalBlankVotes: number | null
    nationalInvalidVotes: number | null
}

export interface Votes {
    partyName: string
    votes: number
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
