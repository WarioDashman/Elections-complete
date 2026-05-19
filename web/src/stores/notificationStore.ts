import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { AppNotification } from '@/types'
import { getNotifications, getUnreadCount, markAllRead } from '@/services/notificationService'

export const useNotificationStore = defineStore('notification', () => {
    const notifications = ref<AppNotification[]>([])
    const unreadCount = ref(0)
    let pollInterval: ReturnType<typeof setInterval> | null = null

    async function fetchNotifications() {
        try {
            notifications.value = await getNotifications()
            unreadCount.value = notifications.value.filter((n) => !n.read).length
        } catch {
            // not logged in or network error — ignore silently
        }
    }

    async function fetchUnreadCount() {
        try {
            unreadCount.value = await getUnreadCount()
        } catch {
            // ignore
        }
    }

    async function markRead() {
        try {
            await markAllRead()
            notifications.value.forEach((n) => (n.read = true))
            unreadCount.value = 0
        } catch {
            // ignore
        }
    }

    function startPolling() {
        if (pollInterval) return
        fetchUnreadCount()
        pollInterval = setInterval(fetchUnreadCount, 60_000)
    }

    function stopPolling() {
        if (pollInterval) {
            clearInterval(pollInterval)
            pollInterval = null
        }
    }

    return { notifications, unreadCount, fetchNotifications, fetchUnreadCount, markRead, startPolling, stopPolling }
})
