import type { Account } from '@/types'
import api from './api'

export const updateMe = (data: { name: string; email: string }) =>
    api.put<Account>('/accounts/me', data).then((r) => r.data)

export const changePassword = (data: { currentPassword: string; newPassword: string }) =>
    api.put('/accounts/me/password', data)
