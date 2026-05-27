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

export type StancePosition = 'left' | 'centre-left' | 'centre' | 'centre-right' | 'right' | 'neutral'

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
