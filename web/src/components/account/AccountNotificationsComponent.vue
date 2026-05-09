<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-bell text-sm"></i> Notificatie-instellingen
        </h2>

        <div class="flex flex-col gap-4">
            <label
                v-for="setting in settings"
                :key="setting.key"
                class="flex items-center justify-between gap-4 cursor-pointer group"
            >
                <div>
                    <p class="text-sm font-medium text-gray-800">{{ setting.label }}</p>
                    <p class="text-xs text-gray-400 mt-0.5">{{ setting.description }}</p>
                </div>
                <button
                    class="relative w-11 h-6 rounded-full transition-colors duration-200 shrink-0 focus:outline-none"
                    :class="prefs[setting.key] ? 'bg-[#15365F]' : 'bg-gray-200'"
                    @click="toggle(setting.key)"
                >
                    <span
                        class="absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full shadow transition-transform duration-200"
                        :class="prefs[setting.key] ? 'translate-x-5' : 'translate-x-0'"
                    ></span>
                </button>
            </label>
        </div>

        <p class="mt-5 text-xs text-gray-400 flex items-center gap-1.5">
            <i class="fas fa-info-circle"></i>
            Instellingen worden lokaal opgeslagen in je browser.
        </p>
    </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, watch } from 'vue'

const STORAGE_KEY = 'account_notification_prefs'

const settings = [
    { key: 'emailReplies', label: 'Reacties op mijn onderwerpen', description: 'Ontvang een melding wanneer iemand reageert op jouw forum.' },
    { key: 'emailLikes', label: 'Likes op mijn onderwerpen', description: 'Ontvang een melding wanneer iemand jouw forum liket.' },
    { key: 'emailNews', label: 'Nieuwsberichten', description: 'Wekelijks overzicht van nieuwe politieke nieuwsberichten.' },
] as const

type PrefKey = typeof settings[number]['key']

const prefs = reactive<Record<PrefKey, boolean>>({
    emailReplies: true,
    emailLikes: false,
    emailNews: false,
})

onMounted(() => {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) Object.assign(prefs, JSON.parse(saved))
})

watch(prefs, () => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(prefs))
}, { deep: true })

function toggle(key: PrefKey) {
    prefs[key] = !prefs[key]
}
</script>
