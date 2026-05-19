import type { AppNotification } from '@/types'
import api from './api'

export const getNotifications = () =>
    api.get<AppNotification[]>('/notifications').then((r) => r.data)

export const getUnreadCount = () =>
    api.get<{ count: number }>('/notifications/unread-count').then((r) => r.data.count)

export const markAllRead = () =>
    api.post('/notifications/read-all')
