export interface Forum {
    id: number
    title: string
    description: string
    type: string
    author: string
    dateCreated: string
    replyCount: number
}

export interface Reply {
    id: number
    forumId: number
    author: string
    content: string
    dateCreated: string
    dateUpdated: string | null
}

export interface Account {
  id: number
  name: string
  email: string
  role: string
}
