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
