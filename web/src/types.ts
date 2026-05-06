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

export interface Candidate {
  id: number
  firstName: string
  lastName: string
  elected: boolean
  nationalVotes: number
}

export interface Party {
  id: number
  name: string
  abbreviation: string
}

export interface Constituency {
    id: number
    name: string
    cast: number | null
    totalCounted: number | null
    invalidVotes: number | null
    blankVotes: number | null
}
export interface Municipality {
  id: number
  name: string
  totalCounted: number | null
  invalidVotes: number | null
  blankVotes: number | null
}
