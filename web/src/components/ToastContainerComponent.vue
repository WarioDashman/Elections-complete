<script setup lang="ts">
import { useToastStore } from '@/stores/toastStore'
const toastStore = useToastStore()
</script>

<template>
  <Teleport to="body">
    <div class="fixed bottom-6 right-6 z-[200] flex flex-col gap-2 pointer-events-none">
      <TransitionGroup
        enter-active-class="transition duration-300 ease-out"
        enter-from-class="opacity-0 translate-y-3 scale-95"
        enter-to-class="opacity-100 translate-y-0 scale-100"
        leave-active-class="transition duration-200 ease-in"
        leave-from-class="opacity-100 translate-y-0 scale-100"
        leave-to-class="opacity-0 translate-y-3 scale-95"
        move-class="transition-all duration-200"
      >
        <div
          v-for="toast in toastStore.toasts"
          :key="toast.id"
          class="pointer-events-auto flex items-center gap-3 px-4 py-3 rounded-xl shadow-lg text-sm font-medium text-white min-w-[220px] max-w-sm"
          :class="{
            'bg-[var(--primary)]': toast.type === 'success',
            'bg-red-600':   toast.type === 'error',
            'bg-amber-500': toast.type === 'info',
          }"
        >
          <i
            class="text-base shrink-0"
            :class="{
              'fas fa-check-circle':       toast.type === 'success',
              'fas fa-exclamation-circle': toast.type === 'error',
              'fas fa-info-circle':        toast.type === 'info',
            }"
          />
          <span class="flex-1 leading-snug">{{ toast.message }}</span>
          <button
            @click="toastStore.remove(toast.id)"
            class="shrink-0 text-white/60 hover:text-white transition-colors"
          >
            <i class="fas fa-times text-xs" />
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>
