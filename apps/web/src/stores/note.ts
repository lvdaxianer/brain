import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Note, CreateNoteRequest, UpdateNoteRequest } from '@/types'
import { noteApi } from '@/api/note'
import { useAuthStore } from './auth'

export const useNoteStore = defineStore('note', () => {
  const notes = ref<Note[]>([])
  const currentNote = ref<Note | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)

  const authStore = useAuthStore()

  async function fetchNotes(date?: string) {
    isLoading.value = true
    error.value = null
    try {
      notes.value = await noteApi.getNotes({ date })
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to fetch notes'
    } finally {
      isLoading.value = false
    }
  }

  async function fetchNote(id: string) {
    isLoading.value = true
    error.value = null
    try {
      currentNote.value = await noteApi.getNoteById(id)
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to fetch note'
    } finally {
      isLoading.value = false
    }
  }

  async function createNote(data: CreateNoteRequest) {
    isLoading.value = true
    error.value = null
    try {
      const note = await noteApi.createNote(data)
      notes.value.unshift(note)
      return note
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to create note'
      throw e
    } finally {
      isLoading.value = false
    }
  }

  async function updateNote(id: string, data: UpdateNoteRequest) {
    isLoading.value = true
    error.value = null
    try {
      const updated = await noteApi.updateNote(id, data)
      const index = notes.value.findIndex(n => n.id === id)
      if (index !== -1) {
        notes.value[index] = updated
      }
      if (currentNote.value?.id === id) {
        currentNote.value = updated
      }
      return updated
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to update note'
      throw e
    } finally {
      isLoading.value = false
    }
  }

  async function deleteNote(id: string) {
    isLoading.value = true
    error.value = null
    try {
      await noteApi.deleteNote(id)
      notes.value = notes.value.filter(n => n.id !== id)
      if (currentNote.value?.id === id) {
        currentNote.value = null
      }
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to delete note'
      throw e
    } finally {
      isLoading.value = false
    }
  }

  async function searchNotes(keyword: string) {
    isLoading.value = true
    error.value = null
    try {
      notes.value = await noteApi.searchNotes({ q: keyword })
    } catch (e) {
      error.value = e instanceof Error ? e.message : 'Failed to search notes'
    } finally {
      isLoading.value = false
    }
  }

  return {
    notes,
    currentNote,
    isLoading,
    error,
    fetchNotes,
    fetchNote,
    createNote,
    updateNote,
    deleteNote,
    searchNotes
  }
})