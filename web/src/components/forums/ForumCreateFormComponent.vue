<template>
    <form @submit.prevent="handleSubmit" class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8 flex flex-col gap-6">

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Titel</label>
            <input
                v-model="title"
                type="text"
                placeholder="Geef je onderwerp een duidelijke titel"
                maxlength="255"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] transition-colors"
            />
            <p v-if="errors.title" class="text-xs text-red-500">{{ errors.title }}</p>
        </div>

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Categorie</label>
            <select
                v-model="type"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] bg-[var(--input-bg)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] transition-colors"
            >
                <option value="" disabled>Kies een categorie</option>
                <option value="Uitslag">Uitslag</option>
                <option value="Coalitie">Coalitie</option>
                <option value="Formatie">Formatie</option>
                <option value="Stemgedrag">Stemgedrag</option>
                <option value="Partijen">Partijen</option>
                <option value="Overig">Overig</option>
            </select>
            <p v-if="errors.type" class="text-xs text-red-500">{{ errors.type }}</p>
        </div>

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Verkiezingsjaar</label>
            <select
                v-model="electionYear"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] bg-[var(--input-bg)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] transition-colors"
            >
                <option value="" disabled>Kies een verkiezingsjaar</option>
                <option v-for="year in ELECTION_YEARS" :key="year" :value="`TK${year}`">TK{{ year }}</option>
            </select>
            <p v-if="errors.electionYear" class="text-xs text-red-500">{{ errors.electionYear }}</p>
        </div>

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Beschrijving</label>
            <textarea
                v-model="description"
                rows="6"
                placeholder="Omschrijf het onderwerp dat je wil bespreken..."
                maxlength="2000"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] resize-none transition-colors"
            ></textarea>
            <div class="flex justify-between">
                <p v-if="errors.description" class="text-xs text-red-500">{{ errors.description }}</p>
                <p class="text-xs text-[var(--color-text-muted)] ml-auto tabular-nums">{{ description.length }}/2000</p>
            </div>
        </div>

        <!-- Optional party tag -->
        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">
                Partij taggen <span class="text-[var(--color-text-muted)] font-normal normal-case">(optioneel)</span>
            </label>
            <select
                v-model="partyId"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] bg-[var(--input-bg)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/20 focus:border-[var(--input-border-focus)] transition-colors"
            >
                <option :value="null">Geen partij</option>
                <option v-for="p in parties" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
            <p class="text-xs text-[var(--color-text-muted)]">Volgers van deze partij ontvangen een melding.</p>
        </div>

        <ForumCreateActionsComponent
            :is-submitting="isSubmitting"
            :submit-error="submitError"
            @cancel="emit('cancel')"
        />

    </form>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { usePartyStore } from '@/stores/partyStore'
import { ELECTION_YEARS } from '@/utils/constants'
import ForumCreateActionsComponent from './ForumCreateActionsComponent.vue'

defineProps<{
    isSubmitting: boolean
    submitError: string | null
}>()

const emit = defineEmits<{
    submit: [payload: { title: string; description: string; type: string; electionId: string; partyId: number | null }]
    cancel: []
}>()

const title = ref('')
const description = ref('')
const type = ref('')
const electionYear = ref('')
const partyId = ref<number | null>(null)
const partyStore = usePartyStore()
const errors = ref<{ title?: string; description?: string; type?: string; electionYear?: string }>({})

onMounted(async () => {
    await partyStore.fetchParties('TK2023')
})

const parties = computed(() => partyStore.getParties('TK2023'))

function validate() {
    const e: typeof errors.value = {}
    if (!title.value.trim()) e.title = 'Titel is verplicht.'
    if (!type.value) e.type = 'Kies een categorie.'
    if (!electionYear.value) e.electionYear = 'Kies een verkiezingsjaar.'
    if (!description.value.trim()) e.description = 'Beschrijving is verplicht.'
    errors.value = e
    return Object.keys(e).length === 0
}

function handleSubmit() {
    if (!validate()) return
    emit('submit', {
        title: title.value.trim(),
        description: description.value.trim(),
        type: type.value,
        electionId: electionYear.value,
        partyId: partyId.value,
    })
}
</script>
