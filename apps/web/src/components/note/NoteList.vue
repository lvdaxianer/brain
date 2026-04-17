<script setup lang="ts">
/**
 * NoteList Component
 * Displays a list of notes with create, search, and delete functionality
 *
 * @description
 * This component provides the following features:
 * - Create new notes with rich text content
 * - Search notes by keyword
 * - Delete existing notes with confirmation
 * - Display notes in a responsive card layout
 * - Show loading, error, and empty states
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref, onMounted } from 'vue'
import { useNoteStore } from '@/stores/note'
import { NButton, NInput, NSpace, NAlert, NEmpty, useMessage } from 'naive-ui'

// ============================================================
// State
// ============================================================

/** Controls the visibility of the note editor form */
const showEditor = ref(false)

/** Holds the content of a new note being created */
const newNoteContent = ref('')

/** Search keyword for filtering notes */
const searchKeyword = ref('')

/** Message instance for notifications */
const message = useMessage()

// ============================================================
// Store
// ============================================================

const noteStore = useNoteStore()

// ============================================================
// Lifecycle
// ============================================================

/**
 * Initialize component by fetching all notes from the store
 *
 * @remarks
 * Called once when the component is mounted to the DOM
 */
onMounted(() => {
  noteStore.fetchNotes()
})

// ============================================================
// Event Handlers
// ============================================================

/**
 * Handle note creation
 *
 * @description
 * Validates that the note content is not empty before creating.
 * On success, clears the editor and hides the form.
 *
 * @returns Promise that resolves when note is created
 */
async function handleCreateNote() {
  // Guard: Validate content is not empty/whitespace only
  if (!newNoteContent.value.trim()) {
    return
  }

  // Create note via store action
  await noteStore.createNote({
    content: newNoteContent.value
  })

  // Reset editor state after successful creation
  newNoteContent.value = ''
  showEditor.value = false
  message.success('Note created successfully')
}

/**
 * Handle note deletion with user confirmation
 *
 * @param id - The ID of the note to delete
 *
 * @description
 * Shows a confirmation dialog before deletion to prevent accidental removal.
 * Only deletes if the user confirms the action.
 */
async function handleDeleteNote(id: string) {
  // Show confirmation message and delete if user confirms
  if (confirm('Are you sure you want to delete this note?')) {
    await noteStore.deleteNote(id)
    message.success('Note deleted successfully')
  }
}

/**
 * Handle search or clear search
 *
 * @description
 * If a search keyword is provided, searches notes matching that keyword.
 * Otherwise, fetches all notes to clear the search.
 *
 * @returns Promise that resolves when search completes
 */
async function handleSearch() {
  // Branch: Search with keyword or reset to all notes
  if (searchKeyword.value.trim()) {
    // User provided a keyword - search for matching notes
    await noteStore.searchNotes(searchKeyword.value)
  } else {
    // No keyword - fetch all notes
    await noteStore.fetchNotes()
  }
}

// ============================================================
// Utilities
// ============================================================

/**
 * Format date string for display
 *
 * @param dateStr - ISO 8601 date string from the server
 * @returns Formatted date string (e.g., "Apr 17, 2:00 PM")
 *
 * @description
 * Converts ISO date string to a human-readable format
 * using locale-specific formatting for month, day, and time.
 */
function formatDate(dateStr: string): string {
  return new Date(dateStr).toLocaleDateString('en-US', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<template>
  <!-- ========================================================
       Note List Container
       ======================================================== -->
  <div class="note-list">

    <!-- ====================================================
         Header Section
         Contains page title and primary action button
         ==================================================== -->
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-900 dark:text-white">
        Notes
      </h2>

      <!-- Toggle editor visibility button -->
      <NButton
        @click="showEditor = !showEditor"
        :type="showEditor ? 'default' : 'default'"
        :class="[
          showEditor ? '' : 'bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90'
        ]"
        class="transition-opacity duration-200"
      >
        {{ showEditor ? 'Cancel' : '+ New Note' }}
      </NButton>
    </div>

    <!-- ====================================================
         Note Editor Form
         Shown when user clicks "New Note" button
         ======================================================== -->
    <div
      v-if="showEditor"
      class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 mb-4 border border-white/20 transition-all duration-300"
    >
      <!-- Note content textarea -->
      <NInput
        v-model:value="newNoteContent"
        type="textarea"
        placeholder="What's on your mind?"
        :rows="4"
        class="mb-4"
      />

      <!-- Save button -->
      <NButton
        @click="handleCreateNote"
        class="bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90 transition-opacity duration-200"
      >
        Save Note
      </NButton>
    </div>

    <!-- ====================================================
         Search Bar
         Allows filtering notes by keyword
         ==================================================== -->
    <div class="bg-white/60 dark:bg-gray-800/60 backdrop-blur-sm rounded-2xl p-4 mb-4 border border-white/20">
      <NSpace>
        <!-- Search input field -->
        <NInput
          v-model:value="searchKeyword"
          placeholder="Search notes..."
          @keyup.enter="handleSearch"
          style="width: 300px"
          class="bg-white/50 dark:bg-gray-700/50"
        />

        <!-- Search action button -->
        <NButton @click="handleSearch">
          Search
        </NButton>
      </NSpace>
    </div>

    <!-- ====================================================
         Loading State
         Skeleton animation while fetching notes
         ======================================================== -->
    <div v-if="noteStore.isLoading" class="animate-pulse space-y-3">
      <div class="h-24 bg-white/50 dark:bg-gray-800/50 rounded-2xl" />
      <div class="h-24 bg-white/50 dark:bg-gray-800/50 rounded-2xl" />
    </div>

    <!-- ====================================================
         Error State
         Displayed when API call fails
         ======================================================== -->
    <NAlert v-else-if="noteStore.error" type="error" :show-icon="true" class="mb-4">
      {{ noteStore.error }}
    </NAlert>

    <!-- ====================================================
         Notes List
         Displays all notes as clickable cards
         ======================================================== -->
    <div v-else class="notes-container space-y-3">
      <!-- Individual note card -->
      <div
        v-for="note in noteStore.notes"
        :key="note.id"
        class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-2xl shadow-soft p-4 border border-white/20 cursor-pointer hover:shadow-soft-lg hover:scale-[1.01] transition-all duration-300"
      >
        <!-- Note content - preserves whitespace formatting -->
        <div class="whitespace-pre-wrap mb-3 text-gray-900 dark:text-white">
          {{ note.content }}
        </div>

        <!-- Note metadata row: date and delete action -->
        <div class="flex items-center justify-between text-sm text-gray-500 dark:text-gray-400">
          <!-- Formatted creation date -->
          <span>{{ formatDate(note.createdAt) }}</span>

          <!-- Delete button with stopPropagation to prevent card click -->
          <NButton text size="small" type="error" @click.stop="handleDeleteNote(note.id)">
            Delete
          </NButton>
        </div>
      </div>

      <!-- ====================================================
           Empty State
           Shown when no notes exist
           ======================================================== -->
      <div
        v-if="noteStore.notes.length === 0"
        class="text-center py-12"
      >
        <div class="bg-white/60 dark:bg-gray-800/60 backdrop-blur-sm rounded-3xl p-8 border border-white/20">
          <svg class="w-16 h-16 mx-auto mb-4 text-[#87CEEB]/50" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          <p class="text-gray-500 dark:text-gray-400 mb-4">No notes yet. Create your first note!</p>
          <NButton
            @click="showEditor = true"
            class="bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90 transition-opacity duration-200"
          >
            + New Note
          </NButton>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ========================================================
   Style Notes
   ======================================================== */

/*
 * Spacing: Handled by Tailwind spacing utilities (mb-6, p-4, gap-2)
 * Transitions: Handled by transition-colors and transition-shadow
 * Colors: Use Tailwind color utilities with dark: prefix for dark mode
 */
</style>
