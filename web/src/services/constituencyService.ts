import { get } from './api'

export function getAllConstituencies() {
    return get<unknown[]>('/constituencies')
}
