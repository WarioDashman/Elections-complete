<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--danger-border)] shadow-sm p-8">
        <h2 class="text-base font-bold text-red-600 mb-1 flex items-center gap-2">
            <i class="fas fa-triangle-exclamation text-sm"></i> Account verwijderen
        </h2>
        <p class="text-xs text-[var(--color-text-muted)] mb-6">
            Dit verwijdert je account permanent. Je forums en reacties blijven zichtbaar maar worden anoniem.
        </p>

        <button
            class="px-5 py-2.5 border border-red-300 text-red-600 text-sm font-semibold rounded-xl hover:bg-[var(--danger-bg-hover)] transition-colors"
            @click="showModal = true"
        >
            Account verwijderen
        </button>
    </div>

    <!-- Delete confirmation modal -->
    <ModalComponent
        v-if="showModal"
        variant="danger"
        title="Account definitief verwijderen?"
        description="Dit kan niet ongedaan worden gemaakt. Typ VERWIJDER ter bevestiging."
        confirm-text="Definitief verwijderen"
        :confirm-disabled="confirmText !== 'VERWIJDER' || isDeleting"
        :loading="isDeleting"
        @confirm="handleDelete"
        @cancel="closeModal"
    >
        <div class="flex flex-col gap-1.5">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">
                Typ <span class="font-mono text-red-500">VERWIJDER</span>
            </label>
            <input
                v-model="confirmText"
                type="text"
                placeholder="VERWIJDER"
                class="border border-[var(--danger-input-border)] rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-red-200 focus:border-red-400 transition-colors"
            />
        </div>
        <p v-if="errorMessage" class="text-xs text-red-500 -mt-1">{{ errorMessage }}</p>
    </ModalComponent>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ModalComponent from '@/components/ModalComponent.vue'

defineProps<{ errorMessage?: string | null }>()
const emit = defineEmits<{ delete: [] }>()

const showModal = ref(false)
const confirmText = ref('')
const isDeleting = ref(false)

function closeModal() {
    showModal.value = false
    confirmText.value = ''
}

async function handleDelete() {
    if (confirmText.value !== 'VERWIJDER') return
    isDeleting.value = true
    emit('delete')
}
</script>
