import type { Tag, CreateTagRequest, UpdateTagRequest } from '@/types'
import apiClient from './client'

export const tagApi = {
  getTags: async (): Promise<Tag[]> => {
    const response = await apiClient.get<Tag[]>('/tags')
    return response.data
  },

  getTagById: async (id: string): Promise<Tag> => {
    const response = await apiClient.get<Tag>(`/tags/${id}`)
    return response.data
  },

  createTag: async (data: CreateTagRequest): Promise<Tag> => {
    const response = await apiClient.post<Tag>('/tags', data)
    return response.data
  },

  updateTag: async (id: string, data: UpdateTagRequest): Promise<Tag> => {
    const response = await apiClient.put<Tag>(`/tags/${id}`, data)
    return response.data
  },

  deleteTag: async (id: string): Promise<void> => {
    await apiClient.delete(`/tags/${id}`)
  }
}
