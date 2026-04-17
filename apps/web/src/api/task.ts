import type { Task, CreateTaskRequest, UpdateTaskRequest } from '@/types'
import apiClient from './client'

export const taskApi = {
  getTasks: async (params?: { startDate?: string; endDate?: string }): Promise<Task[]> => {
    const response = await apiClient.get<Task[]>('/tasks', { params })
    return response.data
  },

  getTaskById: async (id: string): Promise<Task> => {
    const response = await apiClient.get<Task>(`/tasks/${id}`)
    return response.data
  },

  createTask: async (data: CreateTaskRequest): Promise<Task> => {
    const response = await apiClient.post<Task>('/tasks', data)
    return response.data
  },

  updateTask: async (id: string, data: UpdateTaskRequest): Promise<Task> => {
    const response = await apiClient.put<Task>(`/tasks/${id}`, data)
    return response.data
  },

  deleteTask: async (id: string): Promise<void> => {
    await apiClient.delete(`/tasks/${id}`)
  },

  completeTask: async (id: string): Promise<Task> => {
    const response = await apiClient.patch<Task>(`/tasks/${id}/complete`)
    return response.data
  },

  uncompleteTask: async (id: string): Promise<Task> => {
    const response = await apiClient.patch<Task>(`/tasks/${id}/uncomplete`)
    return response.data
  },

  searchTasks: async (params: { q?: string; inTrash?: boolean }): Promise<Task[]> => {
    const response = await apiClient.get<Task[]>('/tasks/search', { params })
    return response.data
  },

  getUnfinishedTasks: async (): Promise<Task[]> => {
    const response = await apiClient.get<Task[]>('/tasks/unfinished')
    return response.data
  },

  getTrashTasks: async (): Promise<Task[]> => {
    const response = await apiClient.get<Task[]>('/tasks/trash')
    return response.data
  },

  restoreTask: async (id: string): Promise<Task> => {
    const response = await apiClient.post<Task>(`/tasks/${id}/restore`)
    return response.data
  },

  permanentlyDeleteTask: async (id: string): Promise<void> => {
    await apiClient.delete(`/tasks/${id}/permanent`)
  }
}
