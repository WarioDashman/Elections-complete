import { get } from './api'

export function getAllMunicipalities() {
    return get<unknown[]>('/municipalities')
}
