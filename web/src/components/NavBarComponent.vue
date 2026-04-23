<script setup lang="ts">
import { useRouter, RouterLink } from 'vue-router'

const router = useRouter()
const goToLogin = () => router.push('/login')
const goToRegister = () => router.push('/register')
const goToHome = () => router.push('/')
const goToForums = () => router.push('/forums')
</script>

<template>
    <div class="navbar">
        <div class="left-section">
            <div class="nav-links">
                <RouterLink to="/"
                    ><button @click="goToHome"></button>
                    Home
                </RouterLink>
                <RouterLink to="/forums">
                    <button @click="goToForums">Forums</button>
                </RouterLink>
                <RouterLink to="/login"
                    ><button @click="goToLogin"></button>
                    Login
                </RouterLink>
                <RouterLink to="/register"
                    ><button @click="goToRegister"></button>
                    Register
                </RouterLink>
            </div>
        </div>
    </div>
</template>

<style scoped>
.navbar {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    margin-bottom: 1rem;
    padding: 1rem;
    background-color: #15365f;
    border-bottom: 1px solid #ffff;
}

.nav-links {
    display: flex;
    gap: 6rem;
}

.nav-links a {
    text-decoration: none;
    color: #ffffff;
    font-size: 18px;
    padding: 6px 12px;
    border-radius: 1rem;
    transition: all 0.2s ease;
}

.nav-links a:hover {
    color: var(--color-text-alt);
    background-color: var(--color-primary-hover);
}
</style>
