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
