import type { Account } from '@/types'
import api from './api'

export const getMe = () =>
    api.get<Account>('/authentication/me').then((r) => r.data)
