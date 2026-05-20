export interface PollParty {
    name: string
    seats: number
}

export interface Poll {
    firm: string
    date: string
    parties: PollParty[]
}

export interface ElectionPolls {
    id: string
    label: string
    electionDate: string
    polls: Poll[]
    results: PollParty[]
}

export interface PeilingenData {
    elections: ElectionPolls[]
}

export async function getPeilingen(): Promise<PeilingenData> {
    const res = await fetch('/peilingen.json')
    if (!res.ok) throw new Error('Could not load peilingen data')
    return res.json()
}
