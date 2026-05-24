import { ref } from 'vue'

const isDark = ref(false)

export function useDarkMode() {
    function init() {
        const stored = localStorage.getItem('dark-mode')
        isDark.value = stored !== null
            ? stored === 'true'
            : window.matchMedia('(prefers-color-scheme: dark)').matches
        document.documentElement.classList.toggle('dark', isDark.value)
    }

    function toggle() {
        isDark.value = !isDark.value
        document.documentElement.classList.toggle('dark', isDark.value)
        localStorage.setItem('dark-mode', String(isDark.value))
    }

    return { isDark, toggle, init }
}
