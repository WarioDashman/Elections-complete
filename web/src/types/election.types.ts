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
