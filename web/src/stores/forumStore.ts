import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getForumsPaged } from '@/services/forumService'
import { getMyBookmarks, toggleForumBookmark } from '@/services/bookmarkService'
import { useToastStore } from '@/stores/toastStore'
import type { Forum } from '@/types'

export const useForumStore = defineStore('forums', () => {
  // ── Paginated forum list ───────────────────────────────────────────────────
  const forums        = ref<Forum[]>([])
  const currentPage   = ref(0)
  const totalPages    = ref(0)
  const totalElements = ref(0)
  const loading       = ref(false)
  const error         = ref<string | null>(null)

  // ── Bookmarks ──────────────────────────────────────────────────────────────
  const bookmarkedForumIds = ref<number[]>([])

  // ── Current filter/sort state (kept in store so components stay in sync) ──
  const search      = ref('')
  const activeType  = ref('')
  const sort        = ref('newest')
  const electionId  = ref('TK2023')

  /** Fetch a page from the server with current filters applied. */
  async function fetchPage(page = 0) {
    loading.value = true
    error.value   = null
    try {
      const result = await getForumsPaged({
        search:     search.value.trim()     || undefined,
        type:       activeType.value        || undefined,
        electionId: electionId.value === 'all' ? undefined : (electionId.value || undefined),
        sort:       sort.value,
        page,
        size: 10,
      })
      forums.value        = result.content
      currentPage.value   = result.page
      totalPages.value    = result.totalPages
      totalElements.value = result.totalElements
    } catch {
      error.value = 'Kon forums niet laden.'
    } finally {
      loading.value = false
    }
  }

  /** Apply new filters and reset to page 0. */
  async function applyFilters(params: {
    search?: string
    type?: string
    sort?: string
    electionId?: string
  }) {
    if (params.search    !== undefined) search.value      = params.search
    if (params.type      !== undefined) activeType.value  = params.type
    if (params.sort      !== undefined) sort.value        = params.sort
    if (params.electionId !== undefined) electionId.value = params.electionId
    await fetchPage(0)
  }

  // ── Bookmarks ──────────────────────────────────────────────────────────────
  async function fetchBookmarks() {
    try {
      const data = await getMyBookmarks()
      bookmarkedForumIds.value = data.forumIds
    } catch { /* non-critical */ }
  }

  function isBookmarked(id: number): boolean {
    return bookmarkedForumIds.value.includes(id)
  }

  async function toggleBookmark(id: number) {
    const toast = useToastStore()
    const prev  = isBookmarked(id)
    if (prev) {
      bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
    } else {
      bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
    }
    try {
      const result = await toggleForumBookmark(id)
      if (result.bookmarked && !bookmarkedForumIds.value.includes(id)) {
        bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
      } else if (!result.bookmarked) {
        bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
      }
      toast.show(result.bookmarked ? 'Forum opgeslagen' : 'Bladwijzer verwijderd', result.bookmarked ? 'success' : 'info')
    } catch {
      if (prev) {
        bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
      } else {
        bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
      }
      toast.show('Kon bladwijzer niet opslaan', 'error')
    }
  }

  return {
    forums,
    currentPage,
    totalPages,
    totalElements,
    loading,
    error,
    search,
    activeType,
    sort,
    electionId,
    bookmarkedForumIds,
    fetchPage,
    applyFilters,
    fetchBookmarks,
    isBookmarked,
    toggleBookmark,
  }
})
