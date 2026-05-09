<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-lock text-sm"></i> Wachtwoord wijzigen
        </h2>

        <form @submit.prevent="handleSubmit" class="flex flex-col gap-5">
            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">Huidig wachtwoord</label>
                <div class="relative">
                    <input
                        v-model="currentPassword"
                        :type="showCurrent ? 'text' : 'password'"
                        class="w-full border border-gray-200 rounded-xl px-4 py-3 pr-10 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                    />
                    <button type="button" class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600" @click="showCurrent = !showCurrent">
                        <i :class="showCurrent ? 'fas fa-eye-slash' : 'fas fa-eye'" class="text-xs"></i>
                    </button>
                </div>
                <p v-if="errors.currentPassword" class="text-xs text-red-500">{{ errors.currentPassword }}</p>
            </div>

            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">Nieuw wachtwoord</label>
                <div class="relative">
                    <input
                        v-model="newPassword"
                        :type="showNew ? 'text' : 'password'"
                        class="w-full border border-gray-200 rounded-xl px-4 py-3 pr-10 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                    />
                    <button type="button" class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600" @click="showNew = !showNew">
                        <i :class="showNew ? 'fas fa-eye-slash' : 'fas fa-eye'" class="text-xs"></i>
                    </button>
                </div>
                <p v-if="errors.newPassword" class="text-xs text-red-500">{{ errors.newPassword }}</p>
            </div>

            <div class="flex flex-col gap-1.5">
                <label class="text-xs font-bold text-gray-500 uppercase tracking-wider">Herhaal nieuw wachtwoord</label>
                <input
                    v-model="confirmPassword"
                    type="password"
                    class="border border-gray-200 rounded-xl px-4 py-3 text-sm text-gray-800 focus:outline-none focus:ring-2 focus:ring-[#15365f]/20 focus:border-[#15365f] transition-colors"
                />
                <p v-if="errors.confirmPassword" class="text-xs text-red-500">{{ errors.confirmPassword }}</p>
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
                    Wachtwoord wijzigen
                </button>
            </div>
        </form>
    </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{ isSubmitting: boolean; errorMessage: string | null }>()

const emit = defineEmits<{
    submit: [payload: { currentPassword: string; newPassword: string }]
}>()

const currentPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const showCurrent = ref(false)
const showNew = ref(false)
const errors = ref<{ currentPassword?: string; newPassword?: string; confirmPassword?: string }>({})
const successMessage = ref('')

watch(() => props.isSubmitting, (submitting) => {
    if (!submitting && !props.errorMessage) {
        successMessage.value = 'Wachtwoord gewijzigd.'
        currentPassword.value = ''
        newPassword.value = ''
        confirmPassword.value = ''
    } else {
        successMessage.value = ''
    }
})

function validate() {
    const e: typeof errors.value = {}
    if (!currentPassword.value) e.currentPassword = 'Huidig wachtwoord is verplicht.'
    if (!newPassword.value) e.newPassword = 'Nieuw wachtwoord is verplicht.'
    else if (newPassword.value.length < 6) e.newPassword = 'Minimaal 6 tekens.'
    if (newPassword.value !== confirmPassword.value) e.confirmPassword = 'Wachtwoorden komen niet overeen.'
    errors.value = e
    return Object.keys(e).length === 0
}

function handleSubmit() {
    if (!validate()) return
    successMessage.value = ''
    emit('submit', { currentPassword: currentPassword.value, newPassword: newPassword.value })
}
</script>
