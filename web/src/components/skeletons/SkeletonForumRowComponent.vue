<template>
  <div class="px-5 py-4 border-b border-gray-50 last:border-0 animate-pulse">
    <div class="flex items-start gap-4">
      <!-- Avatar -->
      <div class="w-8 h-8 rounded-full bg-gray-200 shrink-0 mt-0.5" />
      <div class="flex-1 flex flex-col gap-2 min-w-0">
        <!-- Badge + title -->
        <div class="flex items-center gap-2">
          <div class="h-4 w-14 bg-gray-200 rounded-full" />
          <div class="h-4 w-48 bg-gray-200 rounded" />
        </div>
        <!-- Description -->
        <div class="h-3 w-full bg-gray-100 rounded" />
        <div class="h-3 w-4/5 bg-gray-100 rounded" />
        <!-- Meta row -->
        <div class="flex items-center gap-4 mt-1">
          <div class="h-3 w-20 bg-gray-100 rounded" />
          <div class="h-3 w-16 bg-gray-100 rounded" />
          <div class="h-3 w-12 bg-gray-100 rounded ml-auto" />
        </div>
      </div>
    </div>
  </div>
</template>
