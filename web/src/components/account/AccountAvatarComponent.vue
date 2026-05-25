<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8">
        <h2 class="text-base font-bold text-[var(--primary-text)] mb-6 flex items-center gap-2">
            <i class="fas fa-palette text-sm"></i> Profielkleur
        </h2>

        <div class="flex items-center gap-6 mb-6">
            <!-- Live preview avatar -->
            <div
                class="w-16 h-16 rounded-full flex items-center justify-center shrink-0 transition-colors duration-200"
                :style="{ backgroundColor: selectedColor }"
            >
                <span class="text-2xl font-bold" :style="{ color: textColor }">{{ initial }}</span>
            </div>

            <!-- Colour swatches -->
            <div class="flex flex-col gap-2">
                <p class="text-xs text-[var(--color-text-muted)]">Kies een kleur voor je avatar</p>
                <div class="flex items-center gap-2 flex-wrap">
                    <button
                        v-for="color in accountColors"
                        :key="color.value"
                        class="w-8 h-8 rounded-full transition-transform hover:scale-110 border-2"
                        :style="{ backgroundColor: color.value }"
                        :class="selectedColor === color.value ? 'border-[var(--color-heading)] scale-110' : 'border-transparent'"
                        :title="color.label"
                        @click="selectColor(color)"
                    />
                </div>
            </div>
        </div>

        <!-- Save row — same pattern as AccountProfileFormComponent -->
        <div class="flex items-center justify-between pt-2 border-t border-[var(--color-border)]">
            <p v-if="successMessage" class="text-xs text-[var(--color-success-text)] flex items-center gap-1.5">
                <i class="fas fa-circle-check"></i> {{ successMessage }}
            </p>
            <p v-else-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
            <span v-else />

            <button
                :disabled="isSubmitting || !isDirty"
                class="ml-auto px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl
                       hover:bg-[var(--primary-deep)] disabled:opacity-50 transition-colors"
                @click="save"
            >
                <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5"></i>
                Opslaan
            </button>
        </div>
    </div>
</template>

<script setup lang="ts">
import { accountColors } from '@/utils/constants'
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { updateProfileColor } from '@/services/myAccountService'

const props = defineProps<{ initial: string }>()

const STORAGE_KEY = 'account_avatar_color'

const authStore = useAuthStore()

const selectedColor = ref(accountColors[0].value)
const textColor     = ref(accountColors[0].text)
const savedColor    = ref(accountColors[0].value)   // tracks what's persisted

const isSubmitting  = ref(false)
const successMessage = ref('')
const errorMessage  = ref('')

const isDirty = computed(() => selectedColor.value !== savedColor.value)

onMounted(() => {
    // Prefer the value stored on the account (backend), fall back to localStorage
    const backendColor = authStore.account?.profileColor
    const localColor   = localStorage.getItem(STORAGE_KEY)
    const initial      = backendColor ?? localColor ?? accountColors[0].value

    const found = accountColors.find((c) => c.value === initial)
    if (found) {
        selectedColor.value = found.value
        textColor.value     = found.text
        savedColor.value    = found.value
    }
})

function selectColor(color: typeof accountColors[number]) {
    selectedColor.value = color.value
    textColor.value     = color.text
    // Clear feedback whenever the user picks a new swatch
    successMessage.value = ''
    errorMessage.value   = ''
}

async function save() {
    isSubmitting.value   = true
    successMessage.value = ''
    errorMessage.value   = ''
    try {
        const updated = await updateProfileColor(selectedColor.value)
        // Update auth store so avatar everywhere updates immediately
        authStore.setAccount({ ...authStore.account!, ...updated })
        // Keep localStorage in sync for the navbar colour sync
        localStorage.setItem(STORAGE_KEY, selectedColor.value)
        window.dispatchEvent(new Event('storage'))
        savedColor.value     = selectedColor.value
        successMessage.value = 'Wijzigingen opgeslagen.'
    } catch (e: any) {
        errorMessage.value = e?.response?.data?.message ?? 'Opslaan mislukt. Probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}
</script>
