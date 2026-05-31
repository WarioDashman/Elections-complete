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
