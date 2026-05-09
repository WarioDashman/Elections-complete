import api from './api'
import type { ReportRequest, ReportResponse } from '@/types'

export const reportForum = (forumId: string | number, data: ReportRequest): Promise<ReportResponse> =>
    api.post<ReportResponse>(`/reports/forums/${forumId}`, data).then((r) => r.data)

export const reportReply = (replyId: string | number, data: ReportRequest): Promise<ReportResponse> =>
    api.post<ReportResponse>(`/reports/replies/${replyId}`, data).then((r) => r.data)
