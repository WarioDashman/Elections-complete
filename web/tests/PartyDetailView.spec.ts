// C:\Users\gswal\Documents\School\Semester 3 - Ronde 3\Team project\web\src\views\PartyDetailView.spec.ts

// C:\Users\gswal\Documents\School\Semester 3 - Ronde 3\Team project\web\src\views\PartyDetailView.spec.ts
/* eslint-disable @typescript-eslint/no-explicit-any */

import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount, VueWrapper, flushPromises } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
import PartyDetailView from '../src/views/PartyDetailView.vue'
import type { Candidate, Party } from '../src/types'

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
]

const mockParty: Party = {
    id: 1,
    name: 'Test Party',
    electionId: 'TK2023',
    elected: true,
    nationalVotes: 102000,
    description: 'A test party for unit testing',
    leader: 'Test Leader',
    foundingYear: 2020,
}

// ═══════════════════════════════════════════════════════════════════════════════
// 🔧 TEST SETUP & FIXTURES
// ═══════════════════════════════════════════════════════════════════════════════

describe('PartyDetailView.vue', () => {
    let wrapper: VueWrapper
    let router: any

    beforeEach(() => {
        // Setup Pinia
        setActivePinia(createPinia())

        // Setup Router
        router = createRouter({
            history: createMemoryHistory(),
            routes: [
                {
                    path: '/party/:id',
                    name: 'PartyDetail',
                    component: PartyDetailView,
                    props: true,
                },
            ],
        })

        // Mock service functions
        vi.mock('@/services/partyService', () => ({
            getParty: vi.fn(() => Promise.resolve(mockParty)),
        }))

        vi.mock('@/services/candidateService', () => ({
            getCandidatesByParty: vi.fn(() => Promise.resolve(mockCandidates)),
        }))

        vi.mock('@/services/chesService', () => ({
            getNlChesParties: vi.fn(() => Promise.resolve([])),
            findChesByDutchName: vi.fn(() => null),
            lrgenToPercent: vi.fn((val) => (val / 10) * 100),
        }))

        vi.mock('@/services/fractieService', () => ({
            getActiveFracties: vi.fn(() => Promise.resolve([])),
        }))

        vi.mock('@/services/followService', () => ({
            followParty: vi.fn(() => Promise.resolve()),
            unfollowParty: vi.fn(() => Promise.resolve()),
            isFollowingParty: vi.fn(() => Promise.resolve(false)),
        }))
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ✅ 1. COMPONENT INITIALIZATION TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Component Initialization', () => {
        it('should mount successfully', () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            expect(wrapper.exists()).toBe(true)
        })

        it('should initialize default state correctly', async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            // Wait for initial loading
            await flushPromises()

            const vm = wrapper.vm as any
            expect(vm.filterElected).toBe('all')
            expect(vm.sortBy).toBe('listPosition')
            expect(vm.sortOrder).toBe('asc')
        })

        it('should reset search query when party id changes', async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            const store = vm.candidateStore

            // Set search query
            store.setSearchQuery('test')
            expect(store.searchQuery).toBe('test')

            // Change party id
            await wrapper.setProps({ id: '2' })
            await flushPromises()

            // Search should be reset
            expect(store.searchQuery).toBe('')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔍 2. FILTERING LOGIC TESTS (Happy Paths)
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Filtering - Happy Paths', () => {
        beforeEach(async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates
            await wrapper.vm.$nextTick()
        })

        it('should show all candidates when filter is "all"', () => {
            const vm = wrapper.vm as any
            vm.filterElected = 'all'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(4)
        })

        it('should show only elected candidates when filter is "elected"', () => {
            const vm = wrapper.vm as any
            vm.filterElected = 'elected'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(2)
            expect(visible.every((c: Candidate) => c.elected === true)).toBe(true)
        })

        it('should show only non-elected candidates when filter is "not-elected"', () => {
            const vm = wrapper.vm as any
            vm.filterElected = 'not-elected'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(2)
            expect(visible.every((c: Candidate) => c.elected === false)).toBe(true)
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 📊 3. SORTING LOGIC TESTS (All Directions)
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Sorting Logic', () => {
        beforeEach(async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates
            await wrapper.vm.$nextTick()
        })

        describe('Sort by Position', () => {
            it('should sort by list position ascending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'listPosition'
                vm.sortOrder = 'asc'

                const visible = vm.visibleCandidates
                expect(visible[0].listPosition).toBe(1)
                expect(visible[1].listPosition).toBe(2)
                expect(visible[visible.length - 1].listPosition).toBe(4)
            })

            it('should sort by list position descending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'listPosition'
                vm.sortOrder = 'desc'

                const visible = vm.visibleCandidates
                expect(visible[0].listPosition).toBe(4)
                expect(visible[1].listPosition).toBe(3)
                expect(visible[visible.length - 1].listPosition).toBe(1)
            })
        })

        describe('Sort by Name', () => {
            it('should sort by first name alphabetically ascending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'firstName'
                vm.sortOrder = 'asc'

                const visible = vm.visibleCandidates
                expect(visible[0].firstName).toBe('Alice')
                expect(visible[1].firstName).toBe('Bob')
                expect(visible[2].firstName).toBe('Carol')
                expect(visible[3].firstName).toBe('David')
            })

            it('should sort by first name alphabetically descending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'firstName'
                vm.sortOrder = 'desc'

                const visible = vm.visibleCandidates
                expect(visible[0].firstName).toBe('David')
                expect(visible[1].firstName).toBe('Carol')
                expect(visible[2].firstName).toBe('Bob')
                expect(visible[3].firstName).toBe('Alice')
            })
        })

        describe('Sort by Votes', () => {
            it('should sort by votes descending (highest first) when asc', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'nationalVotes'
                vm.sortOrder = 'asc'

                const visible = vm.visibleCandidates
                // nationalVotes sorts in descending order regardless of sortOrder
                expect(visible[0].nationalVotes).toBe(50000)
                expect(visible[1].nationalVotes).toBe(35000)
                expect(visible[visible.length - 1].nationalVotes).toBe(5000)
            })

            it('should sort by votes ascending (lowest first) when desc', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'nationalVotes'
                vm.sortOrder = 'desc'

                const visible = vm.visibleCandidates
                expect(visible[0].nationalVotes).toBe(5000)
                expect(visible[1].nationalVotes).toBe(12000)
                expect(visible[visible.length - 1].nationalVotes).toBe(50000)
            })
        })

        describe('Sort by Ranking', () => {
            it('should sort by ranking ascending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'ranking'
                vm.sortOrder = 'asc'

                const visible = vm.visibleCandidates
                expect(visible[0].ranking).toBe(1)
                expect(visible[1].ranking).toBe(2)
                expect(visible[visible.length - 1].ranking).toBe(8)
            })

            it('should sort by ranking descending', () => {
                const vm = wrapper.vm as any
                vm.sortBy = 'ranking'
                vm.sortOrder = 'desc'

                const visible = vm.visibleCandidates
                expect(visible[0].ranking).toBe(8)
                expect(visible[1].ranking).toBe(5)
                expect(visible[visible.length - 1].ranking).toBe(1)
            })
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔎 4. SEARCH/FILTER LOGIC TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Search Functionality', () => {
        beforeEach(async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates
            await wrapper.vm.$nextTick()
        })

        it('should filter candidates by first name', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('alice')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].firstName).toBe('Alice')
        })

        it('should filter candidates by last name', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('bakker')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].lastName).toBe('Bakker')
        })

        it('should filter candidates by initials', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('cc')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].initials).toBe('CC')
        })

        it('should filter candidates by locality (city)', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('amsterdam')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(2)
            expect(visible.every((c: Candidate) => c.locality === 'Amsterdam')).toBe(true)
        })

        it('should return no results when search matches nothing', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('nonexistent')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(0)
        })

        it('should be case-insensitive', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('ALICE')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].firstName).toBe('Alice')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔗 5. COMBINED FILTER + SORT + SEARCH TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Combined Filtering, Sorting, and Search', () => {
        beforeEach(async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates
            await wrapper.vm.$nextTick()
        })

        it('should combine search + elected filter', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('amsterdam')
            vm.filterElected = 'elected'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].firstName).toBe('Alice')
            expect(visible[0].elected).toBe(true)
            expect(visible[0].locality).toBe('Amsterdam')
        })

        it('should combine filter + sorting with specific order', () => {
            const vm = wrapper.vm as any
            vm.filterElected = 'not-elected'
            vm.sortBy = 'nationalVotes'
            vm.sortOrder = 'asc'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(2)
            expect(visible[0].nationalVotes).toBe(12000) // Carol
            expect(visible[1].nationalVotes).toBe(5000) // David
        })

        it('should handle search + filter + sort together', () => {
            const vm = wrapper.vm as any
            vm.candidateStore.setSearchQuery('amsterdam') // Alice + Carol
            vm.filterElected = 'not-elected' // Only Carol
            vm.sortBy = 'firstName'
            vm.sortOrder = 'asc' // Carol

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(1)
            expect(visible[0].firstName).toBe('Carol')
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // ❌ 6. UNHAPPY PATH TESTS (Edge Cases & Errors)
    // ═══════════════════════════════════════════════════════════════════════════

    describe('Unhappy Paths - Edge Cases', () => {
        it('should handle empty candidates list', async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = []
            await wrapper.vm.$nextTick()

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(0)
        })

        it('should handle candidates with null/undefined fields', () => {
            const incompleteCandidates: Candidate[] = [
                {
                    id: 1,
                    firstName: undefined,
                    lastName: undefined,
                    listPosition: 1,
                    elected: true,
                },
                {
                    id: 2,
                    initials: undefined,
                    locality: undefined,
                    listPosition: 2,
                    elected: false,
                },
            ]

            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = incompleteCandidates
            vm.sortBy = 'firstName'
            vm.sortOrder = 'asc'

            // Should not throw, should handle gracefully
            expect(() => {
                const visible = vm.visibleCandidates
                expect(visible).toHaveLength(2)
            }).not.toThrow()
        })

        it('should return empty array when search matches no candidates', () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates
            vm.candidateStore.setSearchQuery('xyz123')

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(0)
        })

        it('should handle filter results with no matches', () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = mockCandidates.filter((c) => c.elected === true)
            vm.filterElected = 'not-elected'

            const visible = vm.visibleCandidates
            expect(visible).toHaveLength(0)
        })

        it('should preserve table ordering with missing ranking values', () => {
            const candidatesWithMissingRanking: Candidate[] = [
                { id: 1, firstName: 'Alice', listPosition: 1, ranking: undefined },
                { id: 2, firstName: 'Bob', listPosition: 2, ranking: 1 },
                { id: 3, firstName: 'Carol', listPosition: 3, ranking: undefined },
            ]

            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any
            vm.candidates = candidatesWithMissingRanking
            vm.sortBy = 'ranking'
            vm.sortOrder = 'asc'

            expect(() => {
                const visible = vm.visibleCandidates
                expect(visible.length).toBeGreaterThan(0)
            }).not.toThrow()
        })
    })

    // ═══════════════════════════════════════════════════════════════════════════
    // 🔄 7. STATE RESET TESTS
    // ═══════════════════════════════════════════════════════════════════════════

    describe('State Reset on Party Change', () => {
        it('should reset all filters when party changes', async () => {
            wrapper = mount(PartyDetailView, {
                props: { id: '1' },
                global: {
                    plugins: [createPinia(), router],
                    stubs: {
                        CandidatesTable: true,
                        AlertBannerComponent: true,
                        InfoCardComponent: true,
                        TagListComponent: true,
                        StatusBadgeComponent: true,
                        PartyTimelineComponent: true,
                        PartyActivityFeedComponent: true,
                        SearchInputComponent: true,
                    },
                },
            })

            const vm = wrapper.vm as any

            // Set custom state
            vm.filterElected = 'elected'
            vm.sortBy = 'nationalVotes'
            vm.sortOrder = 'desc'
            vm.candidateStore.setSearchQuery('test')

            // Change party
            await wrapper.setProps({ id: '2' })
            await flushPromises()

            // Verify reset
            expect(vm.filterElected).toBe('all')
            expect(vm.sortBy).toBe('listPosition')
            expect(vm.sortOrder).toBe('asc')
            expect(vm.candidateStore.searchQuery).toBe('')
        })
    })
})
