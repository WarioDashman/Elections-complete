<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue'

/**
 * Universal modal / dialog component.
 *
 * Variants:
 *  - 'default' → navy confirm button (neutral actions)
 *  - 'danger'  → red confirm button + red title (destructive actions)
 *  - 'info'    → navy confirm button, no cancel (informational prompts)
 *
 * Slots:
 *  - default  → optional custom body content (rendered between description and footer)
 *  - #footer  → replace the entire footer (confirm + cancel buttons)
 *
 * Emits:
 *  - confirm  → fired when the confirm button is clicked
 *  - cancel   → fired when Cancel, ✕, backdrop or Escape is activated
 */
const props = withDefaults(defineProps<{
    title: string
    description?: string | null
    confirmText?: string
    cancelText?: string
    variant?: 'default' | 'danger' | 'info'
    loading?: boolean
    confirmDisabled?: boolean
    /** Hide the default footer entirely (use #footer slot instead, or for info-only panels) */
    hideFooter?: boolean
    /** Hide the cancel button – useful for single-action dialogs */
    hideCancel?: boolean
}>(), {
    confirmText: 'Bevestigen',
    cancelText: 'Annuleren',
    variant: 'default',
    loading: false,
    confirmDisabled: false,
    hideFooter: false,
    hideCancel: false,
})

const emit = defineEmits<{
    confirm: []
    cancel: []
}>()

function onKey(e: KeyboardEvent) {
    if (e.key === 'Escape') emit('cancel')
}

onMounted(() => {
    document.addEventListener('keydown', onKey)
    document.body.style.overflow = 'hidden'
})
onUnmounted(() => {
    document.removeEventListener('keydown', onKey)
    document.body.style.overflow = ''
})
</script>

<template>
    <Teleport to="body">
        <div
            class="fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center z-[100] px-4"
            @click.self="emit('cancel')"
        >
            <div class="bg-[var(--surface-card)] rounded-2xl shadow-xl w-full max-w-sm flex flex-col gap-5 p-6 animate-modal">

                <!-- ── Header ───────────────────────────────────────────────── -->
                <div class="flex items-start justify-between gap-3">
                    <div class="flex-1">
                        <h3
                            class="text-base font-bold flex items-center gap-2"
                            :class="variant === 'danger' ? 'text-red-600' : 'text-[var(--color-heading)]'"
                        >
                            <i v-if="variant === 'danger'" class="fas fa-triangle-exclamation text-sm shrink-0"></i>
                            <i v-else-if="variant === 'info'" class="fas fa-circle-info text-sm shrink-0 text-[var(--primary-text)]"></i>
                            {{ title }}
                        </h3>
                        <p v-if="description" class="text-sm text-[var(--color-text-muted)] mt-1 leading-relaxed">{{ description }}</p>
                    </div>
                    <button
                        @click="emit('cancel')"
                        class="shrink-0 w-7 h-7 flex items-center justify-center rounded-lg text-[var(--color-text-muted)] hover:text-[var(--color-text-muted)] hover:bg-[var(--color-background-soft)] transition-colors -mt-0.5 -mr-1"
                        title="Sluiten"
                    >
                        <i class="fas fa-xmark text-sm"></i>
                    </button>
                </div>

                <!-- ── Body slot ────────────────────────────────────────────── -->
                <slot />

                <!-- ── Footer ──────────────────────────────────────────────── -->
                <slot name="footer">
                    <div v-if="!hideFooter" class="flex gap-3">
                        <button
                            v-if="!hideCancel"
                            @click="emit('cancel')"
                            class="flex-1 px-4 py-2.5 rounded-xl border border-[var(--color-border)] text-sm text-[var(--color-text)] hover:bg-[var(--surface)] transition-colors"
                        >
                            {{ cancelText }}
                        </button>
                        <button
                            @click="emit('confirm')"
                            :disabled="confirmDisabled || loading"
                            :class="[
                                'px-4 py-2.5 rounded-xl text-sm font-semibold transition-colors disabled:opacity-50',
                                hideCancel ? 'w-full' : 'flex-1',
                                variant === 'danger'
                                    ? 'bg-red-500 text-white hover:bg-red-600'
                                    : 'bg-[var(--primary)] text-white hover:bg-[var(--primary-deep)]',
                            ]"
                        >
                            <i v-if="loading" class="fas fa-spinner fa-spin mr-1.5"></i>
                            {{ confirmText }}
                        </button>
                    </div>
                </slot>

            </div>
        </div>
    </Teleport>
</template>

<style scoped>
@keyframes modal-in {
    from { opacity: 0; transform: scale(0.95) translateY(8px); }
    to   { opacity: 1; transform: scale(1)    translateY(0);   }
}
.animate-modal {
    animation: modal-in 0.18s ease-out both;
}
</style>
