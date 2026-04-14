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
