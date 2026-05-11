import api from './api'
import type { TkPersonProfile } from '@/types'

export async function getTkPersonProfile(firstName: string, lastName: string): Promise<TkPersonProfile | null> {
    try {
        const response = await api.get<TkPersonProfile>('/tk/person-profile', {
            params: { firstName, lastName },
        })
        return response.data
    } catch {
        return null
    }
}
