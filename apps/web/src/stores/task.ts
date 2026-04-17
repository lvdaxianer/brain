import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Task, CreateTaskRequest, UpdateTaskRequest, Tag } from '@/types'
import { taskApi } from '@/api/task'
import { format, parseISO, startOfMonth, endOfMonth, eachDayOfInterval } from 'date-fns'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref<Task[]>([])
  const currentDate = ref(new Date())
  const viewMode = ref<'day' | 'week' | 'month' | 'year'>('month')
  const loading = ref(false)
  const error = ref('')
  const selectedTags = ref<Tag[]>([])

  const filteredTasks = computed(() => {
    if (selectedTags.value.length === 0) {
      return tasks.value
    }
    const tagIds = selectedTags.value.map(t => t.id)
    return tasks.value.filter(task =>
      task.tags.some(tag => tagIds.includes(tag.id))
    )
  })

  const monthDays = computed(() => {
    const start = startOfMonth(currentDate.value)
    const end = endOfMonth(currentDate.value)
    return eachDayOfInterval({ start, end })
  })

  async function fetchTasks(startDate?: string, endDate?: string) {
    loading.value = true
    error.value = ''
    try {
      const start = startDate || format(startOfMonth(currentDate.value), 'yyyy-MM-dd')
      const end = endDate || format(endOfMonth(currentDate.value), 'yyyy-MM-dd')
      tasks.value = await taskApi.getTasks({ startDate: start, endDate: end })
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to fetch tasks'
    } finally {
      loading.value = false
    }
  }

  async function createTask(data: CreateTaskRequest) {
    loading.value = true
    error.value = ''
    try {
      const task = await taskApi.createTask(data)
      tasks.value.push(task)
      return task
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to create task'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function updateTask(id: string, data: UpdateTaskRequest) {
    loading.value = true
    error.value = ''
    try {
      const updated = await taskApi.updateTask(id, data)
      const index = tasks.value.findIndex(t => t.id === id)
      if (index !== -1) {
        tasks.value[index] = updated
      }
      return updated
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to update task'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function deleteTask(id: string) {
    loading.value = true
    error.value = ''
    try {
      await taskApi.deleteTask(id)
      const index = tasks.value.findIndex(t => t.id === id)
      if (index !== -1) {
        tasks.value.splice(index, 1)
      }
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to delete task'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function toggleComplete(id: string) {
    const task = tasks.value.find(t => t.id === id)
    if (!task) return

    try {
      if (task.isCompleted) {
        await taskApi.uncompleteTask(id)
        task.isCompleted = false
      } else {
        await taskApi.completeTask(id)
        task.isCompleted = true
      }
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to update task'
      throw e
    }
  }

  function setViewMode(mode: 'day' | 'week' | 'month' | 'year') {
    viewMode.value = mode
  }

  function setCurrentDate(date: Date) {
    currentDate.value = date
  }

  function toggleTagFilter(tag: Tag) {
    const index = selectedTags.value.findIndex(t => t.id === tag.id)
    if (index === -1) {
      selectedTags.value.push(tag)
    } else {
      selectedTags.value.splice(index, 1)
    }
  }

  function clearTagFilter() {
    selectedTags.value = []
  }

  return {
    tasks,
    currentDate,
    viewMode,
    loading,
    error,
    selectedTags,
    filteredTasks,
    monthDays,
    fetchTasks,
    createTask,
    updateTask,
    deleteTask,
    toggleComplete,
    setViewMode,
    setCurrentDate,
    toggleTagFilter,
    clearTagFilter
  }
})