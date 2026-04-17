import apiClient from './client'

export interface DashboardStats {
  totalTasks: number
  completedTasks: number
  unfinishedTasks: number
  completionRate: number
  tasksByDate: Record<string, number>
  tasksByCycleType: Record<string, number>
  todayTasks: number
  todayCompletedCount: number
  weekTasks: number
  weekCompletedCount: number
}

export const statsApi = {
  getDashboard: async (): Promise<DashboardStats> => {
    const response = await apiClient.get<DashboardStats>('/stats/dashboard')
    return response.data
  },

  getCompletionRate: async (): Promise<{ completionRate: number }> => {
    const response = await apiClient.get<{ completionRate: number }>('/stats/completion-rate')
    return response.data
  },

  getDistribution: async (): Promise<Record<string, number>> => {
    const response = await apiClient.get<Record<string, number>>('/stats/distribution')
    return response.data
  }
}