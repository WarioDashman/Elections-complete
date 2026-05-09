import api from './api'

export interface SavedNews {
    url: string
    title: string
    imageUrl: string | null
    source: string | null
    publishedAt: string | null
}

export interface MyBookmarks {
    forumIds: number[]
    news: SavedNews[]
}

export const getMyBookmarks = (): Promise<MyBookmarks> =>
    api.get<MyBookmarks>('/accounts/me/bookmarks').then((r) => r.data)

export const toggleForumBookmark = (forumId: number): Promise<{ bookmarked: boolean }> =>
    api.post(`/accounts/me/bookmarks/forums/${forumId}`).then((r) => r.data)

export const toggleNewsBookmark = (article: {
    url: string
    title: string
    imageUrl?: string | null
    source?: string | null
    publishedAt?: string | null
}): Promise<{ bookmarked: boolean }> =>
    api.post('/accounts/me/bookmarks/news', article).then((r) => r.data)
