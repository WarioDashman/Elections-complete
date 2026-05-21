import type { PollingStation } from '@/types'
import api from './api'

export const getAllPollingStations = (electionId: string): Promise<PollingStation[]> =>
    api.get<PollingStation[]>(`/polling-stations/${electionId}`).then((r) => r.data)

export const getPollingStation = (pollingStationId: string): Promise<PollingStation> =>
    api.get<PollingStation>(`/polling-stations/${pollingStationId}`).then((r) => r.data)
