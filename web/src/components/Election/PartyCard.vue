<script setup lang="ts">
import PartyLogo from '@/components/Election/PartyLogo.vue'
import type { Party } from '@/types'

const props = defineProps<{
  party: Party
  logoUrl?: string
}>()
</script>

<template>
  <RouterLink
    class="block no-underline text-[#111827] hover:opacity-80 transition-opacity"
    :to="{ name: 'PartyDetail', params: { id: props.party.name } }"
  >
    <PartyLogo :name="party.name" :logo-url="logoUrl ?? '/favicon.ico'" />
  </RouterLink>
</template>
