import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAllForums } from '@/services/forumService'
import { getMyBookmarks, toggleForumBookmark } from '@/services/bookmarkService'
import { useToastStore } from '@/stores/toastStore'
import type { Forum } from '@/types'

export const useForumStore = defineStore('forums', () => {
  const allForums = ref<Forum[]>([])
  const loading = ref(false)
  const bookmarkedForumIds = ref<number[]>([])
  const error = ref<string | null>(null)

  /** Fetches all forums from the API. No-ops if data is already loaded. */
  async function fetchForums() {
    if (allForums.value.length) return
    loading.value = true
    try {
      allForums.value = await getAllForums()
    } catch {
      error.value = 'Kon forums niet laden.'
    } finally {
      loading.value = false
    }
  }

  /** Loads the user's bookmarked forum IDs. Should only be called when logged in. */
  async function fetchBookmarks() {
    try {
      const data = await getMyBookmarks()
      bookmarkedForumIds.value = data.forumIds
    } catch {
      /* non-critical */
    }
  }

  function isBookmarked(id: number): boolean {
    return bookmarkedForumIds.value.includes(id)
  }

  async function toggleBookmark(id: number) {
    const toast = useToastStore()
    const prev = isBookmarked(id)
    // Optimistic update
    if (prev) {
      bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
    } else {
      bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
    }
    try {
      const result = await toggleForumBookmark(id)
      // Reconcile with server
      if (result.bookmarked && !bookmarkedForumIds.value.includes(id)) {
        bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
      } else if (!result.bookmarked) {
        bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
      }
      toast.show(result.bookmarked ? 'Forum opgeslagen' : 'Bladwijzer verwijderd', result.bookmarked ? 'success' : 'info')
    } catch {
      // Revert
      if (prev) {
        bookmarkedForumIds.value = [...bookmarkedForumIds.value, id]
      } else {
        bookmarkedForumIds.value = bookmarkedForumIds.value.filter((fid) => fid !== id)
      }
      toast.show('Kon bladwijzer niet opslaan', 'error')
    }
  }

  return {
    allForums,
    loading,
    bookmarkedForumIds,
    error,
    fetchForums,
    fetchBookmarks,
    isBookmarked,
    toggleBookmark,
  }
})
