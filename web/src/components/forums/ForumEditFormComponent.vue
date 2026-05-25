<template>
    <form @submit.prevent="handleSubmit" class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm p-8 flex flex-col gap-6">

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Titel</label>
            <input
                v-model="title"
                type="text"
                placeholder="Geef je onderwerp een duidelijke titel"
                maxlength="255"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/30 focus:border-[var(--primary-text)] transition-colors"
            />
            <p v-if="errors.title" class="text-xs text-red-500">{{ errors.title }}</p>
        </div>

        <div class="flex flex-col gap-2">
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Categorie</label>
            <select
                v-model="type"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] bg-[var(--input-bg)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/30 focus:border-[var(--primary-text)] transition-colors"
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
            <label class="text-xs font-bold text-[var(--color-text-muted)] uppercase tracking-wider">Beschrijving</label>
            <textarea
                v-model="description"
                rows="6"
                placeholder="Omschrijf het onderwerp dat je wil bespreken..."
                maxlength="2000"
                class="border border-[var(--input-border)] rounded-xl px-4 py-3 text-sm text-[var(--color-heading)] focus:outline-none focus:ring-2 focus:ring-[var(--primary-text)]/30 focus:border-[var(--primary-text)] resize-none transition-colors"
            ></textarea>
            <div class="flex justify-between">
                <p v-if="errors.description" class="text-xs text-red-500">{{ errors.description }}</p>
                <p class="text-xs text-[var(--color-text-muted)] ml-auto tabular-nums">{{ description.length }}/2000</p>
            </div>
        </div>

        <ForumEditActionsComponent
            :is-submitting="isSubmitting"
            :submit-error="submitError"
            @cancel="emit('cancel')"
        />

    </form>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import ForumEditActionsComponent from './ForumEditActionsComponent.vue'

const props = defineProps<{
    initialTitle: string
    initialDescription: string
    initialType: string
    isSubmitting: boolean
    submitError: string | null
}>()

const emit = defineEmits<{
    submit: [payload: { title: string; description: string; type: string }]
    cancel: []
}>()

const title = ref(props.initialTitle)
const description = ref(props.initialDescription)
const type = ref(props.initialType)
const errors = ref<{ title?: string; description?: string; type?: string }>({})

// Sync initial values if parent loads them asynchronously
watch(() => props.initialTitle, (v) => { title.value = v })
watch(() => props.initialDescription, (v) => { description.value = v })
watch(() => props.initialType, (v) => { type.value = v })

function validate() {
    const e: typeof errors.value = {}
    if (!title.value.trim()) e.title = 'Titel is verplicht.'
    if (!type.value) e.type = 'Kies een categorie.'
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
    })
}
</script>
