import type { PollingStation } from '@/types'
import api from './api'

export const getAllPollingStations = (): Promise<PollingStation[]> =>
    api.get<PollingStation[]>(`/pollingstations`).then((r) => r.data)

export const getPollingStation = (pollingStationId: string): Promise<PollingStation> =>
    api.get<PollingStation>(`/pollingstations/${pollingStationId}`).then((r) => r.data)
