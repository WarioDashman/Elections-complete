import axios from 'axios'

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8081',
    headers: { 'Content-Type': 'application/json' },
    withCredentials: true,
})

api.interceptors.response.use(
    (response) => response,
    (error) => {
        const url = error.config?.url ?? ''
        if (error.response?.status === 401 && !url.includes('/authentication/me')) {
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export default api
