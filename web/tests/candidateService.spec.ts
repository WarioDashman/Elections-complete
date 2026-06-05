/* eslint-disable @typescript-eslint/no-explicit-any */

import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest'
import {
    getAllCandidates,
    getCandidatesByParty,
    getCandidateById,
} from '../src/services/candidateService'
import api from '../src/services/api'
import type { Candidate, CandidateDetail } from '../src/types'

// Mock de api module
vi.mock('../src/services/api')

// ═══════════════════════════════════════════════════════════════════════════════
// 📋 MOCK DATA
// ═══════════════════════════════════════════════════════════════════════════════

const mockCandidates: Candidate[] = [
    {
        id: 1,
        firstName: 'Alice',
        lastName: 'Anderson',
        initials: 'AA',
        locality: 'Amsterdam',
        listPosition: 1,
        elected: true,
        ranking: 1,
        nationalVotes: 50000,
        electionId: 'TK2023',
    },
    {
        id: 2,
        firstName: 'Bob',
        lastName: 'Bakker',
        initials: 'BB',
        locality: 'Rotterdam',
        listPosition: 2,
        elected: true,
        ranking: 2,
        nationalVotes: 35000,
        electionId: 'TK2023',
    },
    {
        id: 3,
        firstName: 'Carol',
        lastName: 'Chen',
        initials: 'CC',
        locality: 'Amsterdam',
        listPosition: 3,
        elected: false,
        ranking: 5,
        nationalVotes: 12000,
        electionId: 'TK2023',
    },
]

const mockCandidateDetail: CandidateDetail = {
    id: 1,
    firstName: 'Alice',
    lastName: 'Anderson',
    initials: 'AA',
    locality: 'Amsterdam',
    listPosition: 1,
    elected: true,
    ranking: 1,
    nationalVotes: 50000,
    electionId: 'TK2023',
    description: 'Alice is an experienced politician',
}

// ═══════════════════════════════════════════════════════════════════════════════
// 🔧 TEST SETUP
// ═══════════════════════════════════════════════════════════════════════════════

describe('candidateService', () => {
    beforeEach(() => {
        vi.clearAllMocks()
    })

    afterEach(() => {
        vi.clearAllMocks()
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✅ 1. getAllCandidates TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('getAllCandidates()', () => {
        it('should fetch all candidates for an election', async () => {
            const mockResponse = { data: mockCandidates }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getAllCandidates('TK2023')

            expect(api.get).toHaveBeenCalledWith('/elections/TK2023/candidates')
            expect(result).toEqual(mockCandidates)
            expect(result).toHaveLength(3)
        })

        it('should return empty array when no candidates found', async () => {
            const mockResponse = { data: [] }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getAllCandidates('TK2023')

            expect(result).toEqual([])
            expect(result).toHaveLength(0)
        })

        it('should call API with correct election ID', async () => {
            const mockResponse = { data: mockCandidates }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            await getAllCandidates('TK2021')

            expect(api.get).toHaveBeenCalledWith('/elections/TK2021/candidates')
        })

        it('should throw error when API call fails', async () => {
            const error = new Error('Network error')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getAllCandidates('TK2023')).rejects.toThrow('Network error')
        })

        it('should handle API timeout', async () => {
            const error = new Error('Request timeout')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getAllCandidates('TK2023')).rejects.toThrow('Request timeout')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✅ 2. getCandidatesByParty TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('getCandidatesByParty()', () => {
        it('should fetch candidates for a specific party', async () => {
            const mockResponse = { data: mockCandidates }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getCandidatesByParty('TK2023', '1')

            expect(api.get).toHaveBeenCalledWith('/elections/TK2023/parties/1/candidates')
            expect(result).toEqual(mockCandidates)
            expect(result).toHaveLength(3)
        })

        it('should return empty array when party has no candidates', async () => {
            const mockResponse = { data: [] }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getCandidatesByParty('TK2023', '999')

            expect(result).toEqual([])
            expect(result).toHaveLength(0)
        })

        it('should call API with correct election and party IDs', async () => {
            const mockResponse = { data: mockCandidates }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            await getCandidatesByParty('TK2021', '5')

            expect(api.get).toHaveBeenCalledWith('/elections/TK2021/parties/5/candidates')
        })

        it('should handle numeric party ID correctly', async () => {
            const mockResponse = { data: [mockCandidates[0]] }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            await getCandidatesByParty('TK2023', 1 as any)

            expect(api.get).toHaveBeenCalledWith('/elections/TK2023/parties/1/candidates')
        })

        it('should throw 404 error when party not found', async () => {
            const error = new Error('404: Party not found')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getCandidatesByParty('TK2023', '999')).rejects.toThrow('404')
        })

        it('should throw 401 error when unauthorized', async () => {
            const error = new Error('401: Unauthorized')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getCandidatesByParty('TK2023', '1')).rejects.toThrow('401')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✅ 3. getCandidateById TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('getCandidateById()', () => {
        it('should fetch candidate details by ID', async () => {
            const mockResponse = { data: mockCandidateDetail }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getCandidateById('TK2023', '1')

            expect(api.get).toHaveBeenCalledWith('/elections/TK2023/candidates/1')
            expect(result).toEqual(mockCandidateDetail)
            expect(result.firstName).toBe('Alice')
            expect(result.description).toBe('Alice is an experienced politician')

        })

        it('should handle numeric candidate ID', async () => {
            const mockResponse = { data: mockCandidateDetail }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            await getCandidateById('TK2023', 1)

            expect(api.get).toHaveBeenCalledWith('/elections/TK2023/candidates/1')
        })

        it('should fetch correct candidate when given string ID', async () => {
            const mockResponse = { data: mockCandidateDetail }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getCandidateById('TK2023', '1')

            expect(result.id).toBe(1)
            expect(result.firstName).toBe('Alice')
        })

        it('should throw 404 error when candidate not found', async () => {
            const error = new Error('404: Candidate not found')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getCandidateById('TK2023', '999')).rejects.toThrow('404')
        })

        it('should throw 400 error for invalid candidate ID', async () => {
            const error = new Error('400: Invalid candidate ID')
            vi.mocked(api.get).mockRejectedValueOnce(error)

            await expect(getCandidateById('TK2023', 'invalid')).rejects.toThrow('400')
        })

        it('should include biography in response', async () => {
            const mockResponse = { data: mockCandidateDetail }
            vi.mocked(api.get).mockResolvedValueOnce(mockResponse as any)

            const result = await getCandidateById('TK2023', '1')

            expect(result.description).toBeDefined()
            expect(typeof result.description).toBe('string')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔄 4. INTEGRATION TESTS (Multiple calls)
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Service Integration', () => {
        it('should handle sequential API calls correctly', async () => {
            const allResponse = { data: mockCandidates }
            const detailResponse = { data: mockCandidateDetail }

            vi.mocked(api.get)
                .mockResolvedValueOnce(allResponse as any)
                .mockResolvedValueOnce(detailResponse as any)

            const allCandidates = await getAllCandidates('TK2023')
            const candidateDetail = await getCandidateById('TK2023', '1')

            expect(allCandidates).toHaveLength(3)
            expect(candidateDetail.firstName).toBe('Alice')
            expect(api.get).toHaveBeenCalledTimes(2)
        })

        it('should handle mixed success and error scenarios', async () => {
            const successResponse = { data: mockCandidates }
            const error = new Error('500: Server error')

            vi.mocked(api.get)
                .mockResolvedValueOnce(successResponse as any)
                .mockRejectedValueOnce(error)

            const allCandidates = await getAllCandidates('TK2023')
            expect(allCandidates).toHaveLength(3)

            await expect(getCandidateById('TK2023', '1')).rejects.toThrow('500')
        })

        it('should cache different election results independently', async () => {
            const candidatesForTk2023 = { data: mockCandidates }
            const candidatesForTk2021 = { data: [mockCandidates[0]] }

            vi.mocked(api.get)
                .mockResolvedValueOnce(candidatesForTk2023 as any)
                .mockResolvedValueOnce(candidatesForTk2021 as any)

            const result2023 = await getAllCandidates('TK2023')
            const result2021 = await getAllCandidates('TK2021')

            expect(result2023).toHaveLength(3)
            expect(result2021).toHaveLength(1)
            expect(api.get).toHaveBeenCalledTimes(2)
        })
    })
})
