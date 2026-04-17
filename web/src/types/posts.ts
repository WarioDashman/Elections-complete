import { ref, computed, onMounted } from 'vue'

type PostStatus = 'draft' | 'published' | 'archived'

interface Post {
    id: number
    userId: number
    title: string
    body: string
    status: PostStatus
    tags: string[]
    createdAt: string
}
