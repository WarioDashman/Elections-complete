<template>
    <div class="bg-white rounded-2xl border border-red-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-red-600 mb-1 flex items-center gap-2">
            <i class="fas fa-triangle-exclamation text-sm"></i> Account verwijderen
        </h2>
        <p class="text-xs text-gray-400 mb-6">
            Dit verwijdert je account permanent. Je forums en reacties blijven zichtbaar maar worden anoniem.
        </p>

        <div v-if="!confirming">
            <button
                class="px-5 py-2.5 border border-red-300 text-red-600 text-sm font-semibold rounded-xl hover:bg-red-50 transition-colors"
                @click="confirming = true"
            >
                Account verwijderen
            </button>
        </div>

        <div v-else class="flex flex-col gap-4">
            <p class="text-sm text-gray-700 font-medium">Weet je het zeker? Dit kan niet ongedaan worden gemaakt.</p>

            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">
                    Typ <span class="font-mono text-red-500">VERWIJDER</span> ter bevestiging
                </label>
                <input
                    v-model="confirmText"
                    type="text"
                    placeholder="VERWIJDER"
                    class="border border-red-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-red-200 focus:border-red-400 transition-colors"
                />
            </div>

            <p v-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>

            <div class="flex items-center gap-3">
                <button
                    class="px-5 py-2.5 bg-red-600 text-white text-sm font-semibold rounded-xl hover:bg-red-700 disabled:opacity-50 transition-colors"
                    :disabled="confirmText !== 'VERWIJDER' || isDeleting"
                    @click="handleDelete"
                >
                    <i v-if="isDeleting" class="fas fa-spinner fa-spin mr-1.5"></i>
                    Definitief verwijderen
                </button>
                <button
                    class="px-5 py-2.5 text-sm text-gray-500 hover:text-gray-700 transition-colors"
                    @click="confirming = false; confirmText = ''"
                >
                    Annuleren
                </button>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const emit = defineEmits<{ delete: [] }>()

const confirming = ref(false)
const confirmText = ref('')
const isDeleting = ref(false)
const errorMessage = ref<string | null>(null)

defineProps<{ errorMessage?: string | null }>()

async function handleDelete() {
    if (confirmText.value !== 'VERWIJDER') return
    isDeleting.value = true
    emit('delete')
}
</script>
