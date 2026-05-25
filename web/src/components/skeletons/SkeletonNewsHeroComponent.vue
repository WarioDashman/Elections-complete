<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden animate-pulse flex flex-col sm:flex-row">
    <!-- Image -->
    <div class="w-full sm:w-64 shrink-0 aspect-video sm:aspect-auto bg-[var(--color-background-mute)]" />
    <div class="p-6 flex flex-col gap-4 flex-1">
      <div class="h-4 w-20 bg-[var(--color-background-mute)] rounded-full" />
      <div class="flex flex-col gap-2">
        <div class="h-6 w-full bg-[var(--color-background-mute)] rounded" />
        <div class="h-6 w-4/5 bg-[var(--color-background-mute)] rounded" />
      </div>
      <div class="flex flex-col gap-1.5">
        <div class="h-3.5 w-full bg-[var(--color-background-soft)] rounded" />
        <div class="h-3.5 w-11/12 bg-[var(--color-background-soft)] rounded" />
        <div class="h-3.5 w-3/4 bg-[var(--color-background-soft)] rounded" />
      </div>
      <div class="h-3 w-28 bg-[var(--color-background-soft)] rounded mt-auto" />
    </div>
  </div>
</template>
