/* eslint-disable @typescript-eslint/no-explicit-any */

import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount, VueWrapper } from '@vue/test-utils'
import CandidatesTable from '../src/components/parties/CandidatesTable.vue'
import type { Candidate } from '../src/types'

// Mock router
vi.mock('vue-router', () => ({
    useRouter: () => ({
        push: vi.fn(),
    }),
}))

// Mock components
vi.mock('../src/components/LoadingComponent.vue', () => ({
    default: {
        name: 'LoadingComponent',
        props: ['message', 'size'],
        template: '<div class="loading">{{ message ?? \'Laden…\' }}</div>',
    },
}))

vi.mock('../src/components/PaginationComponent.vue', () => ({
    default: {
        name: 'PaginationComponent',
        template: '<div class="pagination">Pagination</div>',
        props: ['page', 'total', 'pageSize'],
        emits: ['update:page'],
    },
}))

// Mock formatters
vi.mock('../src/utils/formatters', () => ({
    formatNumber: (num: number | null | undefined) => num != null ? num.toString() : '—',
    candidateDisplayName: (candidate: any, fallback: string) =>
        candidate.firstName && candidate.lastName
            ? `${candidate.firstName} ${candidate.lastName}`
            : fallback,
}))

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
    {
        id: 4,
        firstName: 'David',
        lastName: 'Dijkstra',
        initials: 'DD',
        locality: 'Utrecht',
        listPosition: 4,
        elected: false,
        ranking: 8,
        nationalVotes: 5000,
        electionId: 'TK2023',
    },
    {
        id: 5,
        firstName: 'Eva',
        lastName: 'Eriksen',
        initials: 'EE',
        locality: 'Den Haag',
        listPosition: 5,
        elected: false,
        ranking: 10,
        nationalVotes: 2000,
        electionId: 'TK2023',
    },
]

// ═══════════════════════════════════════════════════════════════════════════════
// 🔧 TEST SETUP
// ═══════════════════════════════════════════════════════════════════════════════

describe('CandidatesTable.vue', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
        vi.clearAllMocks()
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✅ 1. COMPONENT INITIALIZATION TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Component Initialization', () => {
        it('should mount successfully', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.exists()).toBe(true)
        })

        it('should display table with correct header', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Kandidatenlijst')
            expect(wrapper.text()).toContain('#')
            expect(wrapper.text()).toContain('Kandidaat')
            expect(wrapper.text()).toContain('Stemmen 2023')
        })

        it('should show empty message when no candidates', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Geen kandidaten gevonden voor deze partij')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 📊 2. TABLE RENDERING TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Table Rendering', () => {
        it('should render all candidates in table', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const rows = wrapper.findAll('tbody tr')
            expect(rows.length).toBeGreaterThan(0)
        })

        it('should display candidate names correctly', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Alice Anderson')
            expect(wrapper.text()).toContain('Bob Bakker')
        })

        it('should display list positions correctly', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('#')
            expect(wrapper.text()).toContain('1')
            expect(wrapper.text()).toContain('2')
        })

        it('should display votes correctly', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('50000')
            expect(wrapper.text()).toContain('35000')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 📄 3. PAGINATION TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Pagination', () => {
        it('should paginate candidates (5 per page)', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            expect(vm.paginatedCandidates.length).toBeLessThanOrEqual(5)
        })

        it('should show first page on initial load', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            expect(vm.page).toBe(0)
        })

        it('should reset to first page when candidates change', async () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.page = 2

            await wrapper.setProps({ candidates: [mockCandidates[0]] })
            await wrapper.vm.$nextTick()

            expect(vm.page).toBe(0)
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✨ 4. ELECTED STATUS BADGE TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Elected Status Badge', () => {
        it('should show "Gekozen" badge for elected candidates', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [mockCandidates[0]],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Gekozen')
        })

        it('should not show badge for non-elected candidates', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [mockCandidates[2]],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            // Carol is not elected
            const text = wrapper.text()
            expect(text).not.toContain('Gekozen')
        })

        it('should display ranking for candidates with ranking', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [mockCandidates[0]],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Rang 1')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔄 5. LOADING STATE TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Loading State', () => {
        it('should show loading component when loading=true', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: true,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: { name: 'LoadingComponent', props: ['message', 'size'], template: '<div>{{ message }}</div>' },
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Kandidaten laden…')
        })

        it('should hide loading component when loading=false', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const text = wrapper.text().toLowerCase()
            expect(text).not.toContain('laden')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ⚠️ 6. ERROR STATE TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Error State', () => {
        it('should display error message when error prop is set', () => {
            const errorMessage = 'Fout bij laden van kandidaten'
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [],
                    loading: false,
                    error: errorMessage,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain(errorMessage)
        })

        it('should not display error when error=null', () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.html()).not.toContain('border-l-4')
        })

        it('should display error message instead of candidates', () => {
            const errorMessage = 'API error occurred'
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: errorMessage,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain(errorMessage)
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ❌ 7. EDGE CASES & UNHAPPY PATHS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Edge Cases', () => {
        it('should handle candidates with missing names', () => {
            const candidatesWithMissingNames = [
                {
                    id: 1,
                    firstName: undefined,
                    lastName: undefined,
                    listPosition: 1,
                    elected: true,
                },
            ]

            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: candidatesWithMissingNames as any,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(() => wrapper.vm).not.toThrow()
        })

        it('should handle candidates with null votes', () => {
            const candidatesWithNullVotes = [
                {
                    id: 1,
                    firstName: 'Alice',
                    lastName: 'Anderson',
                    listPosition: 1,
                    elected: true,
                    nationalVotes: null,
                },
            ]

            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: candidatesWithNullVotes as any,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(() => wrapper.vm).not.toThrow()
        })

        it('should handle zero votes', () => {
            const candidatesWithZeroVotes = [
                {
                    id: 1,
                    firstName: 'Alice',
                    lastName: 'Anderson',
                    listPosition: 1,
                    elected: false,
                    nationalVotes: 0,
                },
            ]

            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: candidatesWithZeroVotes as any,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('0')
        })

        it('should handle very large vote counts', () => {
            const largeVoteCandidates = [
                {
                    id: 1,
                    firstName: 'Alice',
                    lastName: 'Anderson',
                    listPosition: 1,
                    elected: true,
                    nationalVotes: 999999999,
                },
            ]

            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: largeVoteCandidates as any,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('999999999')
        })

        it('should handle candidates with special characters in names', () => {
            const specialCharCandidates = [
                {
                    id: 1,
                    firstName: 'François',
                    lastName: "O'Neill",
                    listPosition: 1,
                    elected: true,
                    nationalVotes: 1000,
                },
            ]

            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: specialCharCandidates as any,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('François')
            expect(wrapper.text()).toContain("O'Neill")
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔗 8. PROP UPDATES TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Prop Updates', () => {
        it('should update table when candidates prop changes', async () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: [mockCandidates[0]],
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            expect(wrapper.text()).toContain('Alice')

            await wrapper.setProps({ candidates: [mockCandidates[1]] })
            await wrapper.vm.$nextTick()

            expect(wrapper.text()).toContain('Bob')
            expect(wrapper.text()).not.toContain('Alice')
        })

        it('should update loading state', async () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: { name: 'LoadingComponent', props: ['message', 'size'], template: '<div>{{ message }}</div>' },
                        PaginationComponent: true,
                    },
                },
            })

            await wrapper.setProps({ loading: true })
            await wrapper.vm.$nextTick()

            expect(wrapper.text()).toContain('Kandidaten laden…')
        })

        it('should update error state', async () => {
            wrapper = mount(CandidatesTable, {
                props: {
                    candidates: mockCandidates,
                    loading: false,
                    error: null,
                },
                global: {
                    stubs: {
                        LoadingComponent: true,
                        PaginationComponent: true,
                    },
                },
            })

            const errorMsg = 'Database connection failed'
            await wrapper.setProps({ error: errorMsg })
            await wrapper.vm.$nextTick()

            expect(wrapper.text()).toContain(errorMsg)
        })
    })
})
