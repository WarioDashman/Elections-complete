<template>
    <div>
        <h2>Top Discussions</h2>
        <ul>
            <li v-for="forum in forums" :key="forum.id">
                <h3>{{ forum.title }}</h3>
                <p>{{ forum.description }}</p>
                <small>{{ forum.userName }}</small>
            </li>
        </ul>
    </div>
</template>

<script setup lang="ts">
import type { Forum } from '@/types';

defineProps<{
    forums: Forum[]
}>();
</script>
