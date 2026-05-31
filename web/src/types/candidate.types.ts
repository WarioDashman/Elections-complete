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
