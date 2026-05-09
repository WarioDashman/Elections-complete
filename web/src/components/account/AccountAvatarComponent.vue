<template>
    <div class="bg-white rounded-2xl border border-gray-100 shadow-sm p-8">
        <h2 class="text-base font-bold text-[#15365F] mb-6 flex items-center gap-2">
            <i class="fas fa-palette text-sm"></i> Profielkleur
        </h2>
        <div class="flex items-center gap-6">
            <div
                class="w-16 h-16 rounded-full flex items-center justify-center shrink-0 transition-colors duration-200"
                :style="{ backgroundColor: selectedColor }"
            >
                <span class="text-2xl font-bold" :style="{ color: textColor }">{{ initial }}</span>
            </div>
            <div class="flex flex-col gap-2">
                <p class="text-xs text-gray-500">Kies een kleur voor je avatar</p>
                <div class="flex items-center gap-2 flex-wrap">
                    <button
                        v-for="color in colors"
                        :key="color.value"
                        class="w-8 h-8 rounded-full transition-transform hover:scale-110 border-2"
                        :style="{ backgroundColor: color.value }"
                        :class="selectedColor === color.value ? 'border-gray-800 scale-110' : 'border-transparent'"
                        :title="color.label"
                        @click="selectColor(color)"
                    ></button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'

const props = defineProps<{ initial: string }>()

const STORAGE_KEY = 'account_avatar_color'

const colors = [
    { value: '#C3A456', label: 'Goud', text: '#15365F' },
    { value: '#15365F', label: 'Marine', text: '#ffffff' },
    { value: '#2563eb', label: 'Blauw', text: '#ffffff' },
    { value: '#16a34a', label: 'Groen', text: '#ffffff' },
    { value: '#dc2626', label: 'Rood', text: '#ffffff' },
    { value: '#9333ea', label: 'Paars', text: '#ffffff' },
    { value: '#0891b2', label: 'Cyaan', text: '#ffffff' },
    { value: '#374151', label: 'Grijs', text: '#ffffff' },
]

const selectedColor = ref(colors[0].value)
const textColor = ref(colors[0].text)

onMounted(() => {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
        const found = colors.find((c) => c.value === saved)
        if (found) { selectedColor.value = found.value; textColor.value = found.text }
    }
})

function selectColor(color: typeof colors[0]) {
    selectedColor.value = color.value
    textColor.value = color.text
    localStorage.setItem(STORAGE_KEY, color.value)
}
</script>
