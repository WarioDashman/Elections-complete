<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, type RouteLocationRaw } from 'vue-router'

/**
 * Universal card component used across forums, news and anywhere else a
 * card or list-row is needed.
 *
 * Variants:
 *  - 'grid'  → vertical card (forums featured grid, news article grid)
 *  - 'row'   → horizontal list row with left accent bar (forum list, bookmarks)
 *  - 'hero'  → wide horizontal card with large side image (featured news)
 *
 * Navigation (pick one):
 *  - `to`   → internal router navigation
 *  - `href` → external link (opens in new tab)
 *  - neither → emits 'click', parent handles navigation
 *
 * NOTE: The card wrapper is always a <div> with a programmatic click handler.
 * This avoids nesting <button> inside <a>, which is invalid HTML and causes
 * the bookmark button click to also trigger card navigation in some browsers.
 */

const props = withDefaults(defineProps<{
    variant?: 'grid' | 'row' | 'hero'

    // Content
    image?: string | null
    badge?: string | null
    badgeColor?: 'blue' | 'gold'
    title: string
    description?: string | null
    date?: string | null

    // Optional meta (forums)
    author?: string | null
    replyCount?: number

    // Bookmark
    bookmarked?: boolean
    showBookmark?: boolean

    // Navigation
    to?: RouteLocationRaw | null
    href?: string | null
}>(), {
    variant: 'grid',
    badgeColor: 'blue',
    bookmarked: false,
    showBookmark: false,
})

const emit = defineEmits<{
    click: []
    bookmark: [e: Event]
}>()

const router = useRouter()

// ── Badge styling ────────────────────────────────────────────────────────────
const badgeClass = computed(() =>
    props.badgeColor === 'gold'
        ? 'text-[var(--accent)] uppercase tracking-widest'
        : 'bg-[var(--accent-secondary-light)] text-[var(--accent-secondary)] px-2.5 py-1 rounded-full font-semibold'
)

// ── Navigation handler ───────────────────────────────────────────────────────
// Always use a <div> wrapper + programmatic navigation so that bookmark
// buttons (or any other interactive child) can use @click.stop without
// fighting the browser's native <a> link behaviour.
function navigate() {
    if (props.href) {
        window.open(props.href, '_blank', 'noopener,noreferrer')
    } else if (props.to) {
        router.push(props.to as string)
    } else {
        emit('click')
    }
}
</script>

<template>
    <!-- ═══════════════════════════════════ ROW ═══════════════════════════════ -->
    <template v-if="variant === 'row'">
        <div
            @click="navigate"
            class="group flex items-stretch gap-0 cursor-pointer hover:bg-[var(--primary-tint)] transition-colors duration-150 border-b border-[var(--color-border)] last:border-b-0"
        >
            <!-- Left accent bar -->
            <div class="w-1 shrink-0 bg-transparent group-hover:bg-[var(--primary)] transition-colors duration-150 rounded-l-sm"></div>

            <!-- Content -->
            <div class="flex-1 px-6 py-5 flex flex-col gap-2 min-w-0">
                <div class="flex items-center gap-3">
                    <span v-if="badge" class="text-xs font-semibold" :class="badgeClass">{{ badge }}</span>
                    <span class="text-xs text-[var(--color-text-muted)]">{{ date }}</span>
                </div>

                <p class="text-[var(--color-heading)] font-semibold text-[15px] leading-snug line-clamp-2 group-hover:text-[var(--primary-text)] transition-colors duration-150">
                    {{ title }}
                </p>

                <p v-if="description" class="text-sm text-[var(--color-text-muted)] line-clamp-2 leading-relaxed">
                    {{ description }}
                </p>

                <div v-if="author || replyCount !== undefined" class="flex items-center gap-4 pt-1">
                    <span v-if="author" class="text-xs text-[var(--color-text-muted)] flex items-center gap-1.5">
                        <i class="fas fa-user text-[10px] text-[var(--color-text-muted)]"></i>
                        {{ author }}
                    </span>
                    <span v-if="replyCount !== undefined" class="text-xs text-[var(--color-text-muted)] flex items-center gap-1.5">
                        <i class="fas fa-comment text-[10px] text-[var(--color-text-muted)]"></i>
                        {{ replyCount }} reacties
                    </span>
                </div>
            </div>

            <!-- Bookmark -->
            <button
                v-if="showBookmark"
                @click.stop="emit('bookmark', $event)"
                class="shrink-0 self-center px-3 py-1 transition-colors duration-150"
                :class="bookmarked ? 'text-[var(--accent)]' : 'text-[var(--color-text-muted)] hover:text-[var(--accent)]'"
                :title="bookmarked ? 'Verwijder bladwijzer' : 'Sla op'"
            >
                <i class="fas fa-bookmark text-sm"></i>
            </button>

            <!-- Arrow -->
            <div class="shrink-0 self-center pr-5 text-[var(--color-text-muted)] group-hover:text-[var(--primary-text)] group-hover:translate-x-0.5 transition-all duration-150">
                <i class="fas fa-chevron-right text-xs"></i>
            </div>
        </div>
    </template>

    <!-- ═══════════════════════════════════ HERO ══════════════════════════════ -->
    <template v-else-if="variant === 'hero'">
        <div
            @click="navigate"
            class="block group cursor-pointer"
        >
            <div class="bg-[var(--surface-card)] border border-[var(--color-border)] rounded-xl overflow-hidden shadow-sm hover:shadow-md transition-shadow">
                <div class="flex flex-col md:flex-row">
                    <div v-if="image" class="md:w-96 shrink-0 bg-[var(--color-background-soft)] overflow-hidden">
                        <img
                            :src="image"
                            :alt="title"
                            class="w-full h-56 md:h-full object-cover group-hover:scale-105 transition-transform duration-300"
                        />
                    </div>
                    <div class="p-6 flex flex-col justify-between gap-3">
                        <div>
                            <span v-if="badge" class="text-xs font-semibold" :class="badgeClass">{{ badge }}</span>
                            <h2 class="text-2xl font-bold text-[var(--color-heading)] mt-1 leading-snug group-hover:text-[var(--primary-text)] transition-colors">
                                {{ title }}
                            </h2>
                            <p v-if="description" class="text-[var(--color-text-muted)] text-sm leading-relaxed mt-2 line-clamp-3">
                                {{ description }}
                            </p>
                        </div>
                        <div class="flex items-center justify-between">
                            <span class="text-xs text-[var(--color-text-muted)]">{{ date }}</span>
                            <div class="flex items-center gap-3">
                                <button
                                    v-if="showBookmark"
                                    @click.stop="emit('bookmark', $event)"
                                    class="transition-colors duration-150"
                                    :class="bookmarked ? 'text-[var(--accent)]' : 'text-[var(--color-text-muted)] hover:text-[var(--accent)]'"
                                    :title="bookmarked ? 'Verwijder bladwijzer' : 'Sla op'"
                                >
                                    <i class="fas fa-bookmark text-sm"></i>
                                </button>
                                <span class="text-sm text-[var(--primary-text)] font-medium">Lees meer →</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </template>

    <!-- ═══════════════════════════════════ GRID (default) ═══════════════════ -->
    <template v-else>
        <div
            @click="navigate"
            class="group cursor-pointer h-full block"
        >
            <div class="relative bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 flex flex-col overflow-hidden h-full">
                <!-- Top accent bar (always visible for non-image cards) -->
                <div v-if="!image" class="absolute top-0 left-0 w-full h-1 bg-[var(--primary)] rounded-t-2xl"></div>

                <!-- Image (news cards) -->
                <div v-if="image" class="overflow-hidden bg-[var(--color-background-soft)]">
                    <img
                        :src="image"
                        :alt="title"
                        class="w-full h-44 object-cover group-hover:scale-105 transition-transform duration-300"
                    />
                </div>

                <div class="p-4 pt-6 flex flex-col gap-2 flex-1">
                    <div class="flex items-center justify-between">
                        <span v-if="badge" class="text-xs font-semibold" :class="badgeClass">{{ badge }}</span>
                        <span class="text-xs text-[var(--color-text-muted)] ml-auto">{{ date }}</span>
                    </div>

                    <h3 class="text-[var(--color-heading)] font-bold text-base leading-snug line-clamp-2 group-hover:text-[var(--primary-text)] transition-colors duration-150">
                        {{ title }}
                    </h3>

                    <p v-if="description" class="text-sm text-[var(--color-text-muted)] line-clamp-3 leading-relaxed flex-1">
                        {{ description }}
                    </p>

                    <div class="flex items-center justify-between pt-3 border-t border-[var(--color-border)] mt-auto">
                        <div class="flex items-center gap-3">
                            <span v-if="author" class="text-xs text-[var(--color-text-muted)] flex items-center gap-1.5">
                                <i class="fas fa-user text-[10px] text-[var(--color-text-muted)]"></i>
                                {{ author }}
                            </span>
                            <span v-if="replyCount !== undefined" class="text-xs text-[var(--color-text-muted)] flex items-center gap-1.5">
                                <i class="fas fa-comment text-[10px] text-[var(--color-text-muted)]"></i>
                                {{ replyCount }}
                            </span>
                            <span v-if="!author && !replyCount && date && image" class="text-xs text-[var(--color-text-muted)]">
                                {{ date }}
                            </span>
                        </div>
                        <div class="flex items-center gap-2">
                            <button
                                v-if="showBookmark"
                                @click.stop="emit('bookmark', $event)"
                                class="transition-colors duration-150"
                                :class="bookmarked ? 'text-[var(--accent)]' : 'text-[var(--color-text-muted)] hover:text-[var(--accent)]'"
                                :title="bookmarked ? 'Verwijder bladwijzer' : 'Sla op'"
                            >
                                <i class="fas fa-bookmark text-xs"></i>
                            </button>
                            <span class="text-[var(--primary-text)] text-xs font-semibold opacity-0 group-hover:opacity-100 transition-opacity duration-150">
                                Lees meer →
                            </span>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </template>
</template>
