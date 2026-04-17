export interface User {
  id: string
  email: string
  avatar?: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  userId: string
  email: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
}

export interface Task {
  id: string
  userId: string
  title: string
  description?: string
  date: string
  time?: string
  isCompleted: boolean
  cycleType: CycleType
  cycleValue?: string
  remindDays?: number
  tags: Tag[]
  createdAt: string
  updatedAt: string
  deletedAt?: string
}

export interface Tag {
  id: string
  userId: string
  name: string
  color: string
  createdAt: string
}

export interface Note {
  id: string
  userId: string
  content: string
  date?: string
  createdAt: string
  updatedAt: string
}

export type CycleType = 'NONE' | 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'YEARLY' | 'CRON'

export interface CreateTaskRequest {
  title: string
  description?: string
  date: string
  time?: string
  cycleType?: CycleType
  cycleValue?: string
  remindDays?: number
  tagIds?: string[]
}

export interface UpdateTaskRequest {
  title?: string
  description?: string
  date?: string
  time?: string
  cycleType?: CycleType
  cycleValue?: string
  remindDays?: number
  tagIds?: string[]
}

export interface CreateNoteRequest {
  content: string
  date?: string
}

export interface UpdateNoteRequest {
  content?: string
  date?: string
}

export interface CreateTagRequest {
  name: string
  color: string
}

export interface UpdateTagRequest {
  name?: string
  color?: string
}