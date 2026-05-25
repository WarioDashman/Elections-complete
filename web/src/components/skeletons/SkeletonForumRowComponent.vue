<template>
  <div class="px-5 py-4 border-b border-[var(--color-border)] last:border-0 animate-pulse">
    <div class="flex items-start gap-4">
      <!-- Avatar -->
      <div class="w-8 h-8 rounded-full bg-[var(--color-background-mute)] shrink-0 mt-0.5" />
      <div class="flex-1 flex flex-col gap-2 min-w-0">
        <!-- Badge + title -->
        <div class="flex items-center gap-2">
          <div class="h-4 w-14 bg-[var(--color-background-mute)] rounded-full" />
          <div class="h-4 w-48 bg-[var(--color-background-mute)] rounded" />
        </div>
        <!-- Description -->
        <div class="h-3 w-full bg-[var(--color-background-soft)] rounded" />
        <div class="h-3 w-4/5 bg-[var(--color-background-soft)] rounded" />
        <!-- Meta row -->
        <div class="flex items-center gap-4 mt-1">
          <div class="h-3 w-20 bg-[var(--color-background-soft)] rounded" />
          <div class="h-3 w-16 bg-[var(--color-background-soft)] rounded" />
          <div class="h-3 w-12 bg-[var(--color-background-soft)] rounded ml-auto" />
        </div>
      </div>
    </div>
  </div>
</template>
