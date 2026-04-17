import type { Note, CreateNoteRequest, UpdateNoteRequest } from '@/types'
import apiClient from './client'

export const noteApi = {
  getNotes: async (params?: { date?: string }): Promise<Note[]> => {
    const response = await apiClient.get<Note[]>('/notes', { params })
    return response.data
  },

  getNoteById: async (id: string): Promise<Note> => {
    const response = await apiClient.get<Note>(`/notes/${id}`)
    return response.data
  },

  createNote: async (data: CreateNoteRequest): Promise<Note> => {
    const response = await apiClient.post<Note>('/notes', data)
    return response.data
  },

  updateNote: async (id: string, data: UpdateNoteRequest): Promise<Note> => {
    const response = await apiClient.put<Note>(`/notes/${id}`, data)
    return response.data
  },

  deleteNote: async (id: string): Promise<void> => {
    await apiClient.delete(`/notes/${id}`)
  },

  searchNotes: async (params: { q?: string }): Promise<Note[]> => {
    const response = await apiClient.get<Note[]>('/notes/search', { params })
    return response.data
  }
}