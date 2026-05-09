import type { Account, Reply } from '@/types'
import api from './api'

export const updateMe = (data: { name: string; email: string }) =>
    api.put<Account>('/accounts/me', data).then((r) => r.data)

export const changePassword = (data: { currentPassword: string; newPassword: string }) =>
    api.put('/accounts/me/password', data)

export const deleteMe = () =>
    api.delete('/accounts/me')

export const getMyReplies = () =>
    api.get<Reply[]>('/replies/me').then((r) => r.data)
