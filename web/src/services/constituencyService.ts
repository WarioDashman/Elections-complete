import api from './api'

export const getAllConstituencies = () =>
    api.get<unknown[]>('/constituencies').then((r) => r.data)
