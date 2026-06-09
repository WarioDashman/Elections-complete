import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useForumStore } from '@/stores/forumStore'
import type { Forum } from '@/types'

// Mock the service modules so no real HTTP calls are made
vi.mock('@/services/forumService', () => ({
  getForumsPaged: vi.fn(),
}))

vi.mock('@/services/bookmarkService', () => ({
  getMyBookmarks: vi.fn(),
  toggleForumBookmark: vi.fn(),
}))

import { getForumsPaged } from '@/services/forumService'
import { getMyBookmarks, toggleForumBookmark } from '@/services/bookmarkService'

const mockForums: Forum[] = [
  {
    id: 1,
    title: 'Test forum',
    description: 'Description',
    type: 'GENERAL',
    electionId: 'TK2023',
    author: {
      id: 'abc-123',
      name: 'Test User',
      email: 'test@example.com',
      role: 'USER' as any,
      profileColor: '#3b82f6',
      avatarUrl: null,
    },
    dateCreated: '2024-01-01T10:00:00',
    viewCount: 0,
    likeCount: 3,
    likedByMe: false,
    replyCount: 2,
    partyId: null,
  },
]

const mockPagedResponse = {
  content: mockForums,
  page: 0,
  size: 10,
  totalElements: 1,
  totalPages: 1,
}

describe('forumStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('starts with empty state', () => {
    const store = useForumStore()
    expect(store.forums).toHaveLength(0)
    expect(store.loading).toBe(false)
    expect(store.error).toBeNull()
    expect(store.currentPage).toBe(0)
    expect(store.totalPages).toBe(0)
  })

  it('fetchPage loads forums from service', async () => {
    vi.mocked(getForumsPaged).mockResolvedValueOnce(mockPagedResponse)

    const store = useForumStore()
    await store.fetchPage(0)

    expect(store.forums).toHaveLength(1)
    expect(store.forums[0].title).toBe('Test forum')
    expect(store.totalElements).toBe(1)
    expect(store.totalPages).toBe(1)
    expect(store.loading).toBe(false)
  })

  it('fetchPage sets error on failure', async () => {
    vi.mocked(getForumsPaged).mockRejectedValueOnce(new Error('Network error'))

    const store = useForumStore()
    await store.fetchPage(0)

    expect(store.error).toBe('Kon forums niet laden.')
    expect(store.forums).toHaveLength(0)
  })

  it('applyFilters updates search and fetches page 0', async () => {
    vi.mocked(getForumsPaged).mockResolvedValue(mockPagedResponse)

    const store = useForumStore()
    await store.applyFilters({ search: 'klimaat', sort: 'likes' })

    expect(store.search).toBe('klimaat')
    expect(store.sort).toBe('likes')
    expect(getForumsPaged).toHaveBeenCalledWith(
      expect.objectContaining({ search: 'klimaat', sort: 'likes', page: 0 })
    )
  })

  it('isBookmarked returns false initially', () => {
    const store = useForumStore()
    expect(store.isBookmarked(1)).toBe(false)
  })

  it('isBookmarked returns true after fetchBookmarks', async () => {
    vi.mocked(getMyBookmarks).mockResolvedValueOnce({ forumIds: [1, 2, 3] })

    const store = useForumStore()
    await store.fetchBookmarks()

    expect(store.isBookmarked(1)).toBe(true)
    expect(store.isBookmarked(99)).toBe(false)
  })

  it('toggleBookmark adds id optimistically', async () => {
    vi.mocked(toggleForumBookmark).mockResolvedValueOnce({ bookmarked: true })

    const store = useForumStore()
    expect(store.isBookmarked(1)).toBe(false)

    await store.toggleBookmark(1)

    expect(store.isBookmarked(1)).toBe(true)
  })

  it('toggleBookmark removes id when already bookmarked', async () => {
    vi.mocked(getMyBookmarks).mockResolvedValueOnce({ forumIds: [1] })
    vi.mocked(toggleForumBookmark).mockResolvedValueOnce({ bookmarked: false })

    const store = useForumStore()
    await store.fetchBookmarks()
    expect(store.isBookmarked(1)).toBe(true)

    await store.toggleBookmark(1)
    expect(store.isBookmarked(1)).toBe(false)
  })
})
