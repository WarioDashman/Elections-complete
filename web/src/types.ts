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

export interface AppNotification {
    id: number
    type: string
    title: string
    body: string
    partyId: number | null
    partyName: string | null
    forumId: number | null
    actorId: string | null
    actorName: string | null
    read: boolean
    createdAt: string
}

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
  profileColor?: string
  avatarUrl?: string | null
  memberSince?: string | null
  emailReplies?: boolean
  emailLikes?: boolean
  emailNews?: boolean
}

export interface UserProfile {
    id: string
    name: string
    profileColor?: string | null
    avatarUrl?: string | null
    memberSince?: string | null
    forumCount: number
    totalLikesReceived: number
    totalReplyLikesReceived: number
    replyCount: number
    followerCount: number
    followingCount: number
    followedByMe: boolean
    recentForums: Forum[]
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

export interface PartyPositionDto {
    questionId: number
    partyName: string
    position: 'AGREE' | 'DISAGREE' | 'NEUTRAL'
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
  nationalVotes?: number | null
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

export interface PollingStation {
  id: number
  name: string
  constituencyId: number | null
  municipalityId: number | null
}

export type StancePosition = 'left' | 'centre-left' | 'centre' | 'centre-right' | 'right' | 'neutral'

// ── Chapel Hill Expert Survey (CHES) 2024 ────────────────────────────────────

/** All numeric scores are expert-survey means. See ChesPartyResponse.java for scale details. */
export interface ChesParty {
  partyAbbrev: string
  partyName: string
  /** Derived position label from lrgen. */
  position: StancePosition
  // Left-right
  lrgen: number | null           // 0 (left) → 10 (right)
  lrecon: number | null          // 0 (left) → 10 (right), economic
  // GAL-TAN
  galtan: number | null          // 0 (libertarian) → 10 (authoritarian)
  // EU
  euPosition: number | null      // 1 (anti) → 7 (pro)
  // Policy dimensions (all 0–10)
  immigratePolicy: number | null  // 0 (pro-immigration) → 10 (restrictive)
  redistribution: number | null   // 0 (oppose) → 10 (favour)
  environment: number | null      // 0 (de-prioritise) → 10 (prioritise)
  spendvtax: number | null        // 0 (raise taxes) → 10 (cut spending)
  deregulation: number | null
  civlibLaworder: number | null   // 0 (civil liberties) → 10 (law & order)
  sociallifestyle: number | null  // 0 (conservative) → 10 (liberal)
  multiculturalism: number | null // 0 (assimilation) → 10 (multiculturalism)
  nationalism: number | null      // 0 (cosmopolitan) → 10 (nationalist)
  // Populism
  antieliteSalience: number | null
  peopleVsElite: number | null
  corruptSalience: number | null
}



// ── Tweede Kamer fracties ────────────────────────────────────────────────────

export interface Fractie {
  afkorting: string
  naamNL: string
  naamEN: string | null
  aantalZetels: number
  aantalStemmen: number | null
}

// ── TK person profile (committees + nevenfuncties) ───────────────────────────

export interface TkCommittee {
  naamNL: string
  afkorting: string | null
  functie: string | null
}

export interface TkNevenfunctie {
  functie: string | null
  werkgever: string | null
  vergoedingSoort: string | null
  van: string | null
  totEnMet: string | null
}

export interface TkPersonProfile {
  persoonId: string
  voornamen: string | null
  achternaam: string | null
  fractielabel: string | null
  committees: TkCommittee[]
  nevenfuncties: TkNevenfunctie[]
}
