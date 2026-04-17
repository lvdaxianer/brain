<script setup lang="ts">
/**
 * TaskList Component
 * Displays a sorted list of tasks with completion toggle functionality
 *
 * @description
 * This component provides the following features:
 * - Display tasks in a sorted list (incomplete first, then by date, then by title)
 * - Toggle task completion status with visual feedback
 * - Show task details including title, description, date, time, and tags
 * - Visual distinction between completed and pending tasks
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { computed } from 'vue'
import type { Task } from '@/types'
import { useTaskStore } from '@/stores/task'

// ============================================================
// Props
// ============================================================

/** Array of tasks to display */
const props = defineProps<{
  tasks: Task[]
  /** Optional title to display above the task list */
  title?: string
  /** Whether to show the date for each task */
  showDate?: boolean
}>()

// ============================================================
// Store
// ============================================================

const taskStore = useTaskStore()

// ============================================================
// Computed
// ============================================================

/**
 * Sort tasks by completion status, date, and title
 *
 * @description
 * Sorting priority:
 * 1. Incomplete tasks appear before completed tasks
 * 2. Within the same status, sort by date (ascending)
 * 3. If dates are the same, sort by title (alphabetically)
 *
 * @returns Sorted array of tasks
 */
const sortedTasks = computed(() => {
  return [...props.tasks].sort((a, b) => {
    // Priority 1: Incomplete tasks first
    if (a.isCompleted !== b.isCompleted) {
      // Return 1 to push completed tasks down
      return a.isCompleted ? 1 : -1
    }
    // Priority 2: Sort by date (ascending)
    if (a.date !== b.date) {
      return a.date.localeCompare(b.date)
    }
    // Priority 3: Sort by title (alphabetically)
    return a.title.localeCompare(b.title)
  })
})

// ============================================================
// Event Handlers
// ============================================================

/**
 * Toggle task completion status
 *
 * @param task - The task to toggle
 *
 * @description
 * Calls the store action to toggle the completion status of a task.
 * This updates the visual state and persists the change.
 */
const handleToggle = async (task: Task) => {
  await taskStore.toggleComplete(task.id)
}
</script>

<template>
  <!-- ========================================================
       Task List Container
       ======================================================== -->
  <div class="space-y-2">

    <!-- Optional title header -->
    <h3
      v-if="title"
      class="text-lg font-semibold text-gray-900 dark:text-white mb-3"
    >
      {{ title }}
    </h3>

    <!-- ====================================================
         Empty State
         Shown when there are no tasks to display
         ==================================================== -->
    <div
      v-if="sortedTasks.length === 0"
      class="text-center py-8 bg-white/60 dark:bg-gray-800/60 backdrop-blur-sm rounded-2xl border border-white/20"
    >
      <p class="text-gray-500 dark:text-gray-400">No tasks</p>
    </div>

    <!-- ====================================================
         Task Items List
         Renders each task as an interactive card
         ==================================================== -->
    <div
      v-for="task in sortedTasks"
      :key="task.id"
      class="flex items-start gap-4 p-4 bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-2xl shadow-soft border border-white/20 cursor-pointer hover:shadow-soft-lg hover:scale-[1.01] transition-all duration-300"
    >
      <!-- ----------------------------------------
           Completion Checkbox Button
           Toggle button with animated state changes
           ---------------------------------------- -->
      <button
        @click="handleToggle(task)"
        :class="[
          'mt-1 w-6 h-6 rounded-full border-2 flex-shrink-0 flex items-center justify-center transition-all duration-300 cursor-pointer hover:scale-110 transform-gpu',
          task.isCompleted
            ? 'bg-gradient-to-r from-[#90EE90] to-[#87CEEB] border-transparent shadow-soft'
            : 'border-gray-300 dark:border-gray-600 hover:border-[#87CEEB] hover:bg-[#87CEEB]/10'
        ]"
        :aria-label="task.isCompleted ? 'Mark as incomplete' : 'Mark as complete'"
      >
        <!-- SVG checkmark icon - displayed when completed -->
        <svg
          v-if="task.isCompleted"
          class="w-3 h-3 text-white"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="3"
            d="M5 13l4 4L19 7"
          />
        </svg>
      </button>

      <!-- ----------------------------------------
           Task Content Area
           Contains title, description, and metadata
           ---------------------------------------- -->
      <div class="flex-1 min-w-0">
        <!-- Task title with completion styling -->
        <div :class="[
          'font-medium transition-colors duration-200',
          task.isCompleted
            ? 'text-gray-400 dark:text-gray-500 line-through'
            : 'text-gray-900 dark:text-white'
        ]">
          {{ task.title }}
        </div>

        <!-- Task description (optional) -->
        <div
          v-if="task.description"
          :class="[
            'text-sm text-gray-500 dark:text-gray-400 mt-1 transition-all duration-200',
            task.isCompleted && 'line-through'
          ]"
        >
          {{ task.description }}
        </div>

        <!-- ----------------------------------------
             Tags and Date Metadata Row
             Displays contextual information about the task
             ---------------------------------------- -->
        <div class="flex items-center gap-2 mt-2 flex-wrap">
          <!-- Date and time display -->
          <span
            v-if="showDate || task.date"
            class="text-xs text-gray-500 dark:text-gray-400"
          >
            {{ task.date }}
            <span v-if="task.time">{{ task.time }}</span>
          </span>

          <!-- Tag pills with dynamic colors -->
          <span
            v-for="tag in task.tags"
            :key="tag.id"
            class="px-2 py-0.5 text-xs rounded-full cursor-pointer transition-all duration-200 hover:opacity-80"
            :style="{ backgroundColor: tag.color + '20', color: tag.color }"
          >
            {{ tag.name }}
          </span>
        </div>
      </div>
    </div>
  </div>
</template>