<template>
  <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden animate-pulse">
    <!-- Image placeholder -->
    <div class="w-full aspect-video bg-gray-200" />
    <div class="p-4 flex flex-col gap-3">
      <!-- Badge -->
      <div class="h-4 w-16 bg-gray-200 rounded-full" />
      <!-- Title -->
      <div class="flex flex-col gap-1.5">
        <div class="h-4 w-full bg-gray-200 rounded" />
        <div class="h-4 w-3/4 bg-gray-200 rounded" />
      </div>
      <!-- Summary -->
      <div class="flex flex-col gap-1">
        <div class="h-3 w-full bg-gray-100 rounded" />
        <div class="h-3 w-5/6 bg-gray-100 rounded" />
      </div>
      <!-- Date -->
      <div class="h-3 w-24 bg-gray-100 rounded mt-1" />
    </div>
  </div>
</template>
