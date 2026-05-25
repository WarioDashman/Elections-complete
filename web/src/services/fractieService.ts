import api from './api'
import type { Fractie } from '@/types'

let cache: Fractie[] | null = null

export async function getActiveFracties(): Promise<Fractie[]> {
    if (cache) return cache
    const response = await api.get<Fractie[]>('/fracties')
    cache = response.data
    return cache
}

/** Returns a map keyed by afkorting (upper-cased) for fast lookup */
export async function getFractieByAfkorting(): Promise<Map<string, Fractie>> {
    const fracties = await getActiveFracties()
    const map = new Map<string, Fractie>()
    for (const f of fracties) {
        map.set(f.afkorting.toUpperCase(), f)
    }
    return map
}
