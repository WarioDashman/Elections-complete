<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import { useAuthStore } from '@/stores/authStore'
import { updateNotificationPrefs } from '@/services/myAccountService'

const authStore = useAuthStore()

const settings = [
    { key: 'emailReplies', label: 'Reacties op mijn onderwerpen', description: 'Ontvang een e-mail wanneer iemand reageert op jouw forum.' },
    { key: 'emailLikes',   label: 'Likes op mijn onderwerpen',    description: 'Ontvang een e-mail wanneer iemand jouw forum liket.' },
    { key: 'emailNews',    label: 'Nieuwsberichten',              description: 'Wekelijks overzicht van nieuwe politieke nieuwsberichten.' },
] as const

type PrefKey = typeof settings[number]['key']

const prefs = reactive<Record<PrefKey, boolean>>({
    emailReplies: true,
    emailLikes:   false,
    emailNews:    false,
})

// Track what's saved on the backend so we can detect dirty state
const savedPrefs = reactive<Record<PrefKey, boolean>>({
    emailReplies: true,
    emailLikes:   false,
    emailNews:    false,
})

const isSubmitting   = ref(false)
const successMessage = ref('')
const errorMessage   = ref('')

const isDirty = computed(() =>
    prefs.emailReplies !== savedPrefs.emailReplies ||
    prefs.emailLikes   !== savedPrefs.emailLikes   ||
    prefs.emailNews    !== savedPrefs.emailNews
)

onMounted(() => {
    const account = authStore.account
    if (account) {
        prefs.emailReplies = account.emailReplies ?? true
        prefs.emailLikes   = account.emailLikes   ?? false
        prefs.emailNews    = account.emailNews     ?? false
        Object.assign(savedPrefs, prefs)
    }
})

function toggle(key: PrefKey) {
    prefs[key] = !prefs[key]
    successMessage.value = ''
    errorMessage.value   = ''
}

async function save() {
    isSubmitting.value   = true
    successMessage.value = ''
    errorMessage.value   = ''
    try {
        const updated = await updateNotificationPrefs({ ...prefs })
        authStore.setAccount({ ...authStore.account!, ...updated })
        Object.assign(savedPrefs, prefs)
        successMessage.value = 'Wijzigingen opgeslagen.'
    } catch (e: any) {
        errorMessage.value = e?.response?.data?.message ?? 'Opslaan mislukt. Probeer opnieuw.'
    } finally {
        isSubmitting.value = false
    }
}
</script>

<template>
    <SectionPanelComponent icon="fas fa-bell" title="Notificatie-instellingen">

        <div class="flex flex-col gap-4">
            <label v-for="setting in settings" :key="setting.key"
                class="flex items-center justify-between gap-4 cursor-pointer group"
                @click.prevent="toggle(setting.key)"
            >
                <div>
                    <p class="text-sm font-medium text-[var(--color-heading)]">{{ setting.label }}</p>
                    <p class="text-xs text-[var(--color-text-muted)] mt-0.5">{{ setting.description }}</p>
                </div>
                <button
                    type="button"
                    class="relative w-11 h-6 rounded-full transition-colors duration-200 shrink-0 focus:outline-none"
                    :class="prefs[setting.key] ? 'bg-[var(--accent-secondary)]' : 'bg-[var(--color-background-mute)]'"
                    @click.stop="toggle(setting.key)"
                >
                    <span
                        class="absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full shadow transition-transform duration-200"
                        :class="prefs[setting.key] ? 'translate-x-5' : 'translate-x-0'"
                    />
                </button>
            </label>
        </div>

        <!-- Save row -->
        <div class="flex items-center justify-between pt-5 mt-1 border-t border-[var(--color-border)]">
            <p v-if="successMessage" class="text-xs text-[var(--color-success-text)] flex items-center gap-1.5">
                <i class="fas fa-circle-check" /> {{ successMessage }}
            </p>
            <p v-else-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
            <span v-else />

            <button
                :disabled="isSubmitting || !isDirty"
                class="ml-auto px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl
                       hover:bg-[var(--primary-deep)] disabled:opacity-50 transition-colors"
                @click="save"
            >
                <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5" />
                Opslaan
            </button>
        </div>

    </SectionPanelComponent>
</template>
