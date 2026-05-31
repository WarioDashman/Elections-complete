import axios from 'axios'

const api = axios.create({
    baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8081',
    headers: { 'Content-Type': 'application/json' },
    withCredentials: true,
})

let isRefreshing = false
let failedQueue: Array<{ resolve: () => void; reject: (err: unknown) => void }> = []

function processQueue(error: unknown) {
    failedQueue.forEach((p) => (error ? p.reject(error) : p.resolve()))
    failedQueue = []
}

api.interceptors.response.use(
    (response) => response,
    async (error) => {
        const originalRequest = error.config
        const url: string = originalRequest?.url ?? ''

        // Don't retry refresh/login/register endpoints to avoid infinite loops
        const isAuthEndpoint =
            url.includes('/authentication/login') ||
            url.includes('/authentication/register') ||
            url.includes('/authentication/refresh') ||
            url.includes('/authentication/me')

        if (error.response?.status === 401 && !isAuthEndpoint && !originalRequest._retry) {
            if (isRefreshing) {
                // Queue the request until the refresh completes
                return new Promise((resolve, reject) => {
                    failedQueue.push({
                        resolve: () => resolve(api(originalRequest)),
                        reject,
                    })
                })
            }

            originalRequest._retry = true
            isRefreshing = true

            try {
                await api.post('/authentication/refresh')
                processQueue(null)
                return api(originalRequest)
            } catch (refreshError) {
                processQueue(refreshError)
                window.location.href = '/login'
                return Promise.reject(refreshError)
            } finally {
                isRefreshing = false
            }
        }

        // For /me returning 401, just reject silently (caller handles it)
        return Promise.reject(error)
    }
)

export default api
