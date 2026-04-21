import api from './api'

export const getAllMunicipalities = () =>
    api.get<unknown[]>('/municipalities').then((r) => r.data)
