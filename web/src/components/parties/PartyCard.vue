<script setup lang="ts">
import type { Party } from '@/types'
import StatusBadgeComponent from '@/components/StatusBadgeComponent.vue'
import { imageProxyUrl } from '@/utils/formatters'

const props = defineProps<{ party: Party; liveSeats?: number | null }>()

const onLogoError = (event: Event) => {
  ;(event.target as HTMLImageElement).src = '/favicon.ico'
}
</script>

<template>
  <RouterLink
    class="group flex flex-col no-underline bg-white rounded-xl border border-[#e5e7eb]
           shadow-sm hover:shadow-md hover:-translate-y-1 transition-all duration-200"
    :to="{ name: 'PartyDetail', params: { id: props.party.name } }"
  >
    <!-- Logo area -->
    <div class="h-32 flex items-center justify-center p-4 bg-[#f9fafb] rounded-t-xl border-b border-[#e5e7eb]">
      <img class="max-h-20 max-w-[80%] object-contain"
           :src="imageProxyUrl(party.logoUrl) ?? '/favicon.ico'" :alt="party.name" @error="onLogoError" />
    </div>

    <!-- Info area -->
    <div class="flex flex-col gap-1.5 px-4 py-3">
      <span class="text-sm font-semibold text-[#111827] leading-tight line-clamp-2">{{ party.name }}</span>
      <div class="flex items-center justify-between gap-2 min-w-0">
        <StatusBadgeComponent :elected="party.elected" variant="light" class="text-xs px-2 py-0.5" />
        <span v-if="liveSeats != null" class="text-xs font-semibold text-[var(--primary)] bg-[var(--primary)]/8 px-2 py-0.5 rounded-full shrink-0">
          {{ liveSeats }} zetels
        </span>
      </div>
    </div>
  </RouterLink>
</template>
