import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/authStore'
import { Role } from '@/types'
import type { Account } from '@/types'

const mockUser: Account = {
  id: '11111111-1111-1111-1111-111111111111',
  name: 'Test User',
  email: 'test@example.com',
  role: Role.USER,
  profileColor: '#3b82f6',
  avatarUrl: null,
  memberSince: '2024-01-01T00:00:00',
  emailReplies: true,
  emailLikes: false,
  emailNews: false,
}

const mockAdmin: Account = {
  ...mockUser,
  id: '22222222-2222-2222-2222-222222222222',
  name: 'Admin User',
  email: 'admin@example.com',
  role: Role.ADMIN,
}

describe('authStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('starts with no account', () => {
    const store = useAuthStore()
    expect(store.account).toBeNull()
    expect(store.isLoggedIn).toBe(false)
    expect(store.isAdmin).toBe(false)
  })

  it('sets an account on login', () => {
    const store = useAuthStore()
    store.setAccount(mockUser)
    expect(store.account).toEqual(mockUser)
    expect(store.isLoggedIn).toBe(true)
  })

  it('isAdmin is false for a regular user', () => {
    const store = useAuthStore()
    store.setAccount(mockUser)
    expect(store.isAdmin).toBe(false)
  })

  it('isAdmin is true for an admin account', () => {
    const store = useAuthStore()
    store.setAccount(mockAdmin)
    expect(store.isAdmin).toBe(true)
  })

  it('clears account on logout', () => {
    const store = useAuthStore()
    store.setAccount(mockUser)
    store.clearAccount()
    expect(store.account).toBeNull()
    expect(store.isLoggedIn).toBe(false)
  })
})
