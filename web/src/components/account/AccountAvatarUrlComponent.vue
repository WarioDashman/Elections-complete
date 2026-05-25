<template>
    <SectionPanelComponent icon="fas fa-image" title="Profielfoto">
        <div class="flex flex-col gap-5">

            <!-- Preview -->
            <div class="flex items-center gap-4">
                <UserAvatarComponent
                    :name="authStore.account?.name"
                    :avatar-url="previewUrl || authStore.account?.avatarUrl"
                    :profile-color="authStore.account?.profileColor"
                    size="xl"
                />
                <div class="flex flex-col gap-1">
                    <p class="text-sm font-medium text-[var(--color-heading)]">{{ authStore.account?.name }}</p>
                    <p class="text-xs text-[var(--color-text-muted)]">
                        Voer een URL in naar een profielfoto (bijv. van GitHub, Gravatar of een afbeeldingensite).
                    </p>
                </div>
            </div>

            <!-- URL input -->
            <div>
                <label class="block text-sm font-medium text-[var(--color-text)] mb-1.5">Foto URL</label>
                <input
                    v-model="url"
                    type="url"
                    placeholder="https://..."
                    class="w-full border border-[var(--input-border)] bg-[var(--input-bg)] rounded-xl px-3 py-2.5 text-sm text-[var(--color-text)] focus:outline-none focus:ring-2 focus:ring-[var(--accent)]/30 focus:border-[var(--input-border-focus)] transition-colors"
                />
                <p class="text-xs text-[var(--color-text-muted)] mt-1">Laat leeg om je initialen te gebruiken.</p>
            </div>

            <div class="flex items-center justify-between pt-2 border-t border-[var(--color-border)]">
                <div>
                    <p v-if="successMessage" class="text-xs text-[var(--color-success-text)] flex items-center gap-1.5">
                        <i class="fas fa-circle-check"></i> {{ successMessage }}
                    </p>
                    <p v-else-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
                </div>
                <button
                    :disabled="isSubmitting || !isDirty"
                    @click="save"
                    class="ml-auto px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl hover:bg-[var(--primary-deep)] disabled:opacity-50 transition-colors"
                >
                    <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5"></i>
                    Opslaan
                </button>
            </div>
        </div>
    </SectionPanelComponent>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { updateAvatarUrl } from '@/services/myAccountService'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import UserAvatarComponent from '@/components/UserAvatarComponent.vue'

const authStore = useAuthStore()

const url = ref(authStore.account?.avatarUrl ?? '')
const isSubmitting = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

// Live preview while typing a URL
const previewUrl = computed(() => url.value.trim() || null)

const isDirty = computed(() =>
    (url.value.trim() || null) !== (authStore.account?.avatarUrl ?? null)
)

watch(() => authStore.account?.avatarUrl, (v) => { url.value = v ?? '' })

async function save() {
    isSubmitting.value = true
    successMessage.value = ''
    errorMessage.value = ''
    try {
        const updated = await updateAvatarUrl(url.value.trim() || null)
        authStore.setAccount({ ...authStore.account!, ...updated })
        successMessage.value = 'Profielfoto opgeslagen.'
    } catch {
        errorMessage.value = 'Opslaan mislukt. Controleer de URL en probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}
</script>
