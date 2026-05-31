import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useToastStore } from '@/stores/toastStore'

describe('toastStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.useFakeTimers()
  })

  it('starts with no toasts', () => {
    const store = useToastStore()
    expect(store.toasts).toHaveLength(0)
  })

  it('adds a toast on show()', () => {
    const store = useToastStore()
    store.show('Hello!', 'success')
    expect(store.toasts).toHaveLength(1)
    expect(store.toasts[0].message).toBe('Hello!')
    expect(store.toasts[0].type).toBe('success')
  })

  it('defaults to success type', () => {
    const store = useToastStore()
    store.show('Test message')
    expect(store.toasts[0].type).toBe('success')
  })

  it('adds multiple toasts', () => {
    const store = useToastStore()
    store.show('First', 'success')
    store.show('Second', 'error')
    expect(store.toasts).toHaveLength(2)
  })

  it('removes a toast by id', () => {
    const store = useToastStore()
    store.show('Temporary', 'info')
    const id = store.toasts[0].id
    store.remove(id)
    expect(store.toasts).toHaveLength(0)
  })

  it('auto-removes toast after duration', () => {
    const store = useToastStore()
    store.show('Auto-dismiss', 'success', 3000)
    expect(store.toasts).toHaveLength(1)
    vi.advanceTimersByTime(3000)
    expect(store.toasts).toHaveLength(0)
  })

  it('does not auto-remove when duration is 0', () => {
    const store = useToastStore()
    store.show('Persistent', 'error', 0)
    vi.advanceTimersByTime(10000)
    expect(store.toasts).toHaveLength(1)
  })
})
