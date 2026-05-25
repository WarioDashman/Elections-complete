<template>
  <div class="bg-[var(--surface-card)] rounded-2xl border border-[var(--color-border)] shadow-sm overflow-hidden animate-pulse">
    <!-- Image placeholder -->
    <div class="w-full aspect-video bg-[var(--color-background-mute)]" />
    <div class="p-4 flex flex-col gap-3">
      <!-- Badge -->
      <div class="h-4 w-16 bg-[var(--color-background-mute)] rounded-full" />
      <!-- Title -->
      <div class="flex flex-col gap-1.5">
        <div class="h-4 w-full bg-[var(--color-background-mute)] rounded" />
        <div class="h-4 w-3/4 bg-[var(--color-background-mute)] rounded" />
      </div>
      <!-- Summary -->
      <div class="flex flex-col gap-1">
        <div class="h-3 w-full bg-[var(--color-background-soft)] rounded" />
        <div class="h-3 w-5/6 bg-[var(--color-background-soft)] rounded" />
      </div>
      <!-- Date -->
      <div class="h-3 w-24 bg-[var(--color-background-soft)] rounded mt-1" />
    </div>
  </div>
</template>
