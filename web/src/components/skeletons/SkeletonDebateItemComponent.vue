<template>
  <div class="flex gap-3 items-start animate-pulse">
    <!-- sub-dot -->
    <div class="flex flex-col items-center shrink-0 mt-5">
      <div class="w-2 h-2 rounded-full bg-[var(--color-background-mute)] ring-2 ring-white" />
    </div>
    <!-- Card -->
    <div class="flex-1 bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] p-5 flex gap-5">
      <!-- Time column -->
      <div class="shrink-0 sm:w-24 flex flex-col gap-1.5">
        <div class="h-7 w-16 bg-[var(--color-background-mute)] rounded" />
        <div class="h-3 w-12 bg-[var(--color-background-soft)] rounded" />
      </div>
      <div class="w-px bg-[var(--color-background-soft)] hidden sm:block" />
      <!-- Content -->
      <div class="flex-1 flex flex-col gap-3">
        <div class="h-4 w-24 bg-[var(--color-background-mute)] rounded-full" />
        <div class="h-4 w-full bg-[var(--color-background-mute)] rounded" />
        <div class="h-4 w-3/4 bg-[var(--color-background-soft)] rounded" />
        <div class="flex gap-4 mt-1">
          <div class="h-3 w-28 bg-[var(--color-background-soft)] rounded" />
          <div class="h-3 w-20 bg-[var(--color-background-soft)] rounded ml-auto" />
        </div>
      </div>
    </div>
  </div>
</template>
