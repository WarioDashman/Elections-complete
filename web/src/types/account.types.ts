export enum Role {
  USER = 'USER',
  ADMIN = 'ADMIN',
  DEV = 'DEV',
}

export interface Account {
  id: string
  name: string
  email: string
  role: Role
  profileColor?: string
  avatarUrl?: string | null
  memberSince?: string | null
  emailReplies?: boolean
  emailLikes?: boolean
  emailNews?: boolean
}

export interface UserProfile {
    id: string
    name: string
    profileColor?: string | null
    avatarUrl?: string | null
    memberSince?: string | null
    forumCount: number
    totalLikesReceived: number
    totalReplyLikesReceived: number
    replyCount: number
    followerCount: number
    followingCount: number
    followedByMe: boolean
    recentForums: import('./forum.types').Forum[]
}

export interface UpdateAccountRequest {
    name: string
    email: string
}

export interface ChangePasswordRequest {
    currentPassword: string
    newPassword: string
}
