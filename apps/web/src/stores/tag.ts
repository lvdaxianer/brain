import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Tag } from '@/types'
import apiClient from '@/api/client'

export const useTagStore = defineStore('tag', () => {
  const tags = ref<Tag[]>([])
  const loading = ref(false)
  const error = ref('')

  async function fetchTags() {
    loading.value = true
    error.value = ''
    try {
      const response = await apiClient.get<Tag[]>('/tags')
      tags.value = response.data
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to fetch tags'
    } finally {
      loading.value = false
    }
  }

  async function createTag(name: string, color: string) {
    loading.value = true
    error.value = ''
    try {
      const response = await apiClient.post<Tag>('/tags', { name, color })
      tags.value.push(response.data)
      return response.data
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to create tag'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function updateTag(id: string, name: string, color: string) {
    loading.value = true
    error.value = ''
    try {
      const response = await apiClient.put<Tag>(`/tags/${id}`, { name, color })
      const index = tags.value.findIndex(t => t.id === id)
      if (index !== -1) {
        tags.value[index] = response.data
      }
      return response.data
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to update tag'
      throw e
    } finally {
      loading.value = false
    }
  }

  async function deleteTag(id: string) {
    loading.value = true
    error.value = ''
    try {
      await apiClient.delete(`/tags/${id}`)
      const index = tags.value.findIndex(t => t.id === id)
      if (index !== -1) {
        tags.value.splice(index, 1)
      }
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Failed to delete tag'
      throw e
    } finally {
      loading.value = false
    }
  }

  return {
    tags,
    loading,
    error,
    fetchTags,
    createTag,
    updateTag,
    deleteTag
  }
})