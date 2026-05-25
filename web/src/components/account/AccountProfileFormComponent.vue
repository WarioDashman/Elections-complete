<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { Account } from '@/types'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import FormFieldComponent from '@/components/FormFieldComponent.vue'

const props = defineProps<{ account: Account; isSubmitting: boolean; errorMessage: string | null }>()

const emit = defineEmits<{ submit: [payload: { name: string; email: string }] }>()

const name = ref(props.account.name)
const email = ref(props.account.email)
const errors = ref<{ name?: string; email?: string }>({})
const successMessage = ref('')

const isDirty = computed(() =>
    name.value.trim() !== props.account.name ||
    email.value.trim() !== props.account.email
)

watch(() => props.account, (a) => { name.value = a.name; email.value = a.email })
watch(() => props.isSubmitting, (submitting) => {
    if (!submitting && !props.errorMessage) successMessage.value = 'Wijzigingen opgeslagen.'
    else successMessage.value = ''
})

function validate() {
    const e: typeof errors.value = {}
    if (!name.value.trim()) e.name = 'Naam is verplicht.'
    if (!email.value.trim()) e.email = 'E-mailadres is verplicht.'
    else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.value)) e.email = 'Ongeldig e-mailadres.'
    errors.value = e
    return Object.keys(e).length === 0
}

function handleSubmit() {
    if (!validate()) return
    successMessage.value = ''
    emit('submit', { name: name.value.trim(), email: email.value.trim() })
}
</script>

<template>
    <SectionPanelComponent icon="fas fa-user" title="Profielgegevens">
        <form @submit.prevent="handleSubmit" class="flex flex-col gap-5">

            <FormFieldComponent label="Naam" v-model="name" type="text" :maxlength="100" :error="errors.name" />
            <FormFieldComponent label="E-mailadres" v-model="email" type="email" :error="errors.email" />

            <div class="flex items-center justify-between pt-2">
                <p v-if="successMessage" class="text-xs text-[var(--color-success-text)] flex items-center gap-1.5">
                    <i class="fas fa-circle-check"></i> {{ successMessage }}
                </p>
                <p v-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
                <button type="submit" :disabled="isSubmitting || !isDirty"
                    class="ml-auto px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl hover:bg-[var(--primary-deep)] disabled:opacity-50 transition-colors">
                    <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5"></i>
                    Opslaan
                </button>
            </div>
        </form>
    </SectionPanelComponent>
</template>
