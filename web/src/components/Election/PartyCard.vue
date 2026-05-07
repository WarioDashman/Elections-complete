<script setup lang="ts">
import type { Party } from '@/types'

const props = defineProps<{
  party: Party
}>()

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
      <img
        class="max-h-20 max-w-[80%] object-contain"
        :src="party.logoUrl ?? '/favicon.ico'"
        :alt="party.name"
        @error="onLogoError"
      />
    </div>

    <!-- Info area -->
    <div class="flex flex-col gap-1.5 px-4 py-3">
      <span class="text-sm font-semibold text-[#111827] leading-tight line-clamp-2">
        {{ party.name }}
      </span>
      <span
        class="text-xs font-medium w-fit px-2 py-0.5 rounded-full"
        :class="party.elected
          ? 'bg-green-100 text-green-700'
          : 'bg-gray-100 text-gray-500'"
      >
        {{ party.elected ? 'Gekozen' : 'Niet gekozen' }}
      </span>
    </div>
  </RouterLink>
</template>
