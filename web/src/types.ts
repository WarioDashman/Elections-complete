export type PostStatus = 'draft' | 'published' | 'archived'

export interface Post {
  id: number
  userId: number
  title: string
  body: string
  status: PostStatus
  tags: string[]
  createdAt: string
}

export interface Account {
  id: number
  name: string
  email: string
  role: string
}
