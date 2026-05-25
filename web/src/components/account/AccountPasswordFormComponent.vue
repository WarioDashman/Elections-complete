<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import SectionPanelComponent from '@/components/SectionPanelComponent.vue'
import FormFieldComponent from '@/components/FormFieldComponent.vue'

const props = defineProps<{ isSubmitting: boolean; errorMessage: string | null }>()

const emit = defineEmits<{ submit: [payload: { currentPassword: string; newPassword: string }] }>()

const currentPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const errors = ref<{ currentPassword?: string; newPassword?: string; confirmPassword?: string }>({})
const successMessage = ref('')

const isDirty = computed(() =>
    currentPassword.value.length > 0 &&
    newPassword.value.length > 0 &&
    confirmPassword.value.length > 0
)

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

<template>
    <SectionPanelComponent icon="fas fa-lock" title="Wachtwoord wijzigen">
        <form @submit.prevent="handleSubmit" class="flex flex-col gap-5">

            <FormFieldComponent label="Huidig wachtwoord"       type="password" v-model="currentPassword" :error="errors.currentPassword" />
            <FormFieldComponent label="Nieuw wachtwoord"        type="password" v-model="newPassword"     :error="errors.newPassword" />
            <FormFieldComponent label="Herhaal nieuw wachtwoord" type="password" v-model="confirmPassword" :error="errors.confirmPassword" />

            <div class="flex items-center justify-between pt-2">
                <p v-if="successMessage" class="text-xs text-[var(--color-success-text)] flex items-center gap-1.5">
                    <i class="fas fa-circle-check"></i> {{ successMessage }}
                </p>
                <p v-if="errorMessage" class="text-xs text-red-500">{{ errorMessage }}</p>
                <button type="submit" :disabled="isSubmitting || !isDirty"
                    class="ml-auto px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl hover:bg-[var(--primary-deep)] disabled:opacity-50 transition-colors">
                    <i v-if="isSubmitting" class="fas fa-spinner fa-spin mr-1.5"></i>
                    Wachtwoord wijzigen
                </button>
            </div>
        </form>
    </SectionPanelComponent>
</template>
