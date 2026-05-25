<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
    name?: string | null
    avatarUrl?: string | null
    profileColor?: string | null
    size?: 'xs' | 'sm' | 'md' | 'lg' | 'xl'
    clickable?: boolean
}>(), {
    size: 'md',
    clickable: false,
})

const initial = computed(() =>
    (props.name ?? '?').charAt(0).toUpperCase()
)

const sizeClasses = computed(() => ({
    xs:  'w-5 h-5 text-[9px]',
    sm:  'w-7 h-7 text-[11px]',
    md:  'w-9 h-9 text-sm',
    lg:  'w-12 h-12 text-base',
    xl:  'w-20 h-20 text-2xl',
}[props.size]))

/** Ring + cursor — only shown when clickable */
const ringClass = computed(() =>
    props.clickable ? 'ring-2 ring-[var(--color-border)] hover:ring-[var(--primary-text)] transition-all cursor-pointer hover:opacity-90' : ''
)
</script>

<template>
    <div
        :class="[
            'rounded-full shrink-0 flex items-center justify-center font-bold select-none overflow-hidden',
            sizeClasses,
            ringClass,
        ]"
        :title="name ?? undefined"
    >
        <!-- Profile picture -->
        <img
            v-if="avatarUrl"
            :src="avatarUrl"
            :alt="name ?? 'Avatar'"
            class="w-full h-full object-cover"
            @error="($event.target as HTMLImageElement).style.display = 'none'"
        />
        <!-- Initials fallback -->
        <span
            v-else
            class="w-full h-full flex items-center justify-center"
            :style="profileColor
                ? `background-color: ${profileColor}20; color: ${profileColor}`
                : 'background-color: var(--primary-tint); color: var(--primary-text)'"
        >
            {{ initial }}
        </span>
    </div>
</template>
