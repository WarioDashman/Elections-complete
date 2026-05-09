import type { Account, UpdateAccountRequest, ChangePasswordRequest, Reply } from '@/types'
import api from './api'

export const updateMe = (data: UpdateAccountRequest) =>
    api.put<Account>('/accounts/me', data).then((r) => r.data)

export const changePassword = (data: ChangePasswordRequest) =>
    api.put('/accounts/me/password', data)

export const deleteMe = () =>
    api.delete('/accounts/me')

export const getMyReplies = () =>
    api.get<Reply[]>('/replies/me').then((r) => r.data)
