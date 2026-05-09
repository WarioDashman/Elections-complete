<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-user text-sm"></i> Profielgegevens
        </h2>

        <form @submit.prevent="handleSubmit" class="flex flex-col gap-5">
            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">Naam</label>
                <input
                    v-model="name"
                    type="text"
                    maxlength="100"
                    class="border border-gray-200 rounded-xl px-4 py-3 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                />
                <p v-if="errors.name" class="text-xs text-red-500">{{ errors.name }}</p>
            </div>

            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">E-mailadres</label>
                <input
                    v-model="email"
                    type="email"
                    class="border border-gray-200 rounded-xl px-4 py-3 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                />
                <p v-if="errors.email" class="text-xs text-red-500">{{ errors.email }}</p>
            </div>

            <div class="flex items-center justify-between pt-2">
                <p v-if="successMessage" class="text-xs text-green-600 flex items-center gap-1.5">
                    <i class="fas fa-check-circle"></i> {{ successMessage }}
                </p>
                <p v-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
                <button
                    type="submit"
                    :disabled="isSubmitting"
                    class="ml-auto px-5 py-2.5 bg-[#15365F] text-white text-sm font-semibold rounded-xl hover:bg-[#0d2240] disabled:opacity-50 transition-colors"
                >
                    <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5"></i>
                    Opslaan
                </button>
            </div>
        </form>
    </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Account } from '@/types'

const props = defineProps<{ account: Account; isSubmitting: boolean; errorMessage: string | null }>()

const emit = defineEmits<{
    submit: [payload: { name: string; email: string }]
}>()

const name = ref(props.account.name)
const email = ref(props.account.email)
const errors = ref<{ name?: string; email?: string }>({})
const successMessage = ref('')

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
