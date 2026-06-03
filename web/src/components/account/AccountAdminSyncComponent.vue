<template>
    <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--border)] shadow-sm p-8">
        <h2 class="text-base font-bold text-[var(--color-text)] mb-1 flex items-center gap-2">
            <i class="fas fa-rotate text-sm"></i> Admin — Wikidata sync
        </h2>
        <p class="text-xs text-[var(--color-text-muted)] mb-6">
            Verrijkt alle partijen en kandidaten met Wikidata/Wikipedia data (logo, beschrijving, geboortedatum, etc.).
            Al ingevulde velden worden overgeslagen. De sync draait op de achtergrond.
        </p>

        <!-- Status banner -->
        <div
            v-if="status"
            :class="[
                'text-xs rounded-xl px-4 py-3 mb-4 flex items-center gap-2',
                status === 'started'  ? 'bg-green-50 text-green-700 border border-green-200' :
                status === 'running'  ? 'bg-blue-50 text-blue-700 border border-blue-200' :
                status === 'error'    ? 'bg-red-50 text-red-600 border border-red-200' : ''
            ]"
        >
            <i :class="[
                status === 'started' ? 'fas fa-check' :
                status === 'running' ? 'fas fa-spinner fa-spin' :
                'fas fa-triangle-exclamation'
            ]"></i>
            {{ statusMessage }}
        </div>

        <div class="flex items-center gap-3">
            <button
                :disabled="syncing"
                class="px-5 py-2.5 bg-[var(--primary)] text-white text-sm font-semibold rounded-xl hover:opacity-90 transition-opacity disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-2"
                @click="startSync"
            >
                <i :class="syncing ? 'fas fa-spinner fa-spin' : 'fas fa-rotate'"></i>
                {{ syncing ? 'Bezig...' : 'Start sync' }}
            </button>

            <button
                class="px-5 py-2.5 border border-[var(--border)] text-[var(--color-text-muted)] text-sm font-semibold rounded-xl hover:bg-[var(--surface)] transition-colors"
                @click="checkStatus"
            >
                Controleer status
            </button>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import api from '@/services/api'

type SyncStatus = 'started' | 'running' | 'error' | null

const syncing = ref(false)
const status = ref<SyncStatus>(null)
const statusMessage = ref('')

async function startSync() {
    syncing.value = true
    status.value = null
    try {
        const res = await api.post<{ status: string; message: string }>(
            '/admin/sync-wikidata?partyDelay=300&candidateDelay=300'
        )
        if (res.data.status === 'already_running') {
            status.value = 'running'
            statusMessage.value = 'Een sync is al bezig.'
        } else {
            status.value = 'started'
            statusMessage.value = 'Sync gestart op de achtergrond. Controleer de API logs voor voortgang.'
        }
    } catch (e: any) {
        status.value = 'error'
        statusMessage.value = e?.response?.data?.message ?? 'Sync starten mislukt.'
    } finally {
        syncing.value = false
    }
}

async function checkStatus() {
    try {
        const res = await api.get<{ running: boolean }>('/admin/sync-wikidata/status')
        if (res.data.running) {
            status.value = 'running'
            statusMessage.value = 'Sync is momenteel bezig...'
        } else {
            status.value = 'started'
            statusMessage.value = 'Geen actieve sync.'
        }
    } catch (e: any) {
        status.value = 'error'
        statusMessage.value = e?.response?.data?.message ?? 'Status opvragen mislukt.'
    }
}
</script>
