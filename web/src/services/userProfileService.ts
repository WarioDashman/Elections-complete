import api from './api'
import type { Account, UserProfile } from '@/types'

export const getUserProfile = (id: string) =>
    api.get<UserProfile>(`/users/${id}`).then((r) => r.data)

export const followUser = (id: string) =>
    api.post<{ following: boolean }>(`/users/${id}/follow`).then((r) => r.data)

export const unfollowUser = (id: string) =>
    api.delete<{ following: boolean }>(`/users/${id}/follow`).then((r) => r.data)

export const isFollowingUser = (id: string) =>
    api.get<{ following: boolean }>(`/users/${id}/follow`).then((r) => r.data.following)

export const getMyFollowers = () =>
    api.get<Account[]>('/users/me/followers').then((r) => r.data)

export const getMyFollowing = () =>
    api.get<Account[]>('/users/me/following').then((r) => r.data)
