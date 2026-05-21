import type { PollingStation } from '@/types'
import api from './api'

export const getAllPollingStations = (): Promise<PollingStation[]> =>
    api.get<PollingStation[]>(`/polling-stations`).then((r) => r.data)

export const getPollingStation = (pollingStationId: string): Promise<PollingStation> =>
    api.get<PollingStation>(`/polling-stations/${pollingStationId}`).then((r) => r.data)
