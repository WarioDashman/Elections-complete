import { describe, it, expect } from 'vitest'
import {
  formatDate,
  formatDateLong,
  formatNumber,
  truncate,
  candidateDisplayName,
  barPct,
} from '@/utils/formatters'

describe('formatDate', () => {
  it('formats a valid date string', () => {
    const result = formatDate('2024-01-12')
    expect(result).toContain('2024')
    expect(result).toContain('12')
  })

  it('returns empty string for null', () => {
    expect(formatDate(null)).toBe('')
  })

  it('returns empty string for undefined', () => {
    expect(formatDate(undefined)).toBe('')
  })
})

describe('formatDateLong', () => {
  it('formats a valid date in long Dutch format', () => {
    const result = formatDateLong('2024-03-15')
    expect(result).toContain('2024')
    expect(result).toContain('15')
  })

  it('returns empty string for null', () => {
    expect(formatDateLong(null)).toBe('')
  })
})

describe('formatNumber', () => {
  it('formats zero', () => {
    expect(formatNumber(0)).toBe('0')
  })

  it('formats a large number with Dutch separators', () => {
    const result = formatNumber(1234567)
    expect(result).toContain('1')
    expect(result).toContain('234')
    expect(result).toContain('567')
  })

  it('returns — for null', () => {
    expect(formatNumber(null)).toBe('—')
  })

  it('returns — for undefined', () => {
    expect(formatNumber(undefined)).toBe('—')
  })
})

describe('truncate', () => {
  it('does not truncate short text', () => {
    expect(truncate('Hello', 10)).toBe('Hello')
  })

  it('truncates text that exceeds maxLength', () => {
    const result = truncate('Hello World', 5)
    expect(result).toHaveLength(6) // 5 chars + ellipsis
    expect(result.endsWith('…')).toBe(true)
  })

  it('does not truncate text exactly at maxLength', () => {
    expect(truncate('Hello', 5)).toBe('Hello')
  })
})

describe('candidateDisplayName', () => {
  it('returns first + last name', () => {
    expect(candidateDisplayName({ firstName: 'Jan', lastName: 'Jansen' })).toBe('Jan Jansen')
  })

  it('uses initials when firstName is missing', () => {
    expect(candidateDisplayName({ initials: 'J.', lastName: 'Jansen' })).toBe('J. Jansen')
  })

  it('returns only lastName when no first name or initials', () => {
    expect(candidateDisplayName({ lastName: 'Jansen' })).toBe('Jansen')
  })

  it('returns fallback when all fields are empty', () => {
    expect(candidateDisplayName({})).toBe('Onbekende kandidaat')
  })

  it('uses custom fallback', () => {
    expect(candidateDisplayName({}, 'Onbekend')).toBe('Onbekend')
  })
})

describe('barPct', () => {
  it('returns 0 for null score', () => {
    expect(barPct(null)).toBe(0)
  })

  it('returns 50 for midpoint', () => {
    expect(barPct(5, 0, 10)).toBe(50)
  })

  it('clamps to 0 for below minimum', () => {
    expect(barPct(-5, 0, 10)).toBe(0)
  })

  it('clamps to 100 for above maximum', () => {
    expect(barPct(15, 0, 10)).toBe(100)
  })

  it('returns 100 for max value', () => {
    expect(barPct(10, 0, 10)).toBe(100)
  })
})
