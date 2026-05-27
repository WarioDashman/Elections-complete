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
