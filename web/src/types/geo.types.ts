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
