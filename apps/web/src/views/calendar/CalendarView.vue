<script setup lang="ts">
/**
 * CalendarView - Main calendar page view
 * Displays tasks in a monthly calendar grid with navigation
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref, onMounted, onUnmounted, computed, nextTick, watch } from 'vue'
import { useTaskStore } from '@/stores/task'
import { useTagStore } from '@/stores/tag'
import { useAuthStore } from '@/stores/auth'
import {
  format,
  startOfMonth,
  endOfMonth,
  startOfWeek,
  endOfWeek,
  eachDayOfInterval,
  isSameMonth,
  isSameDay,
  addMonths,
  subMonths,
  addWeeks,
  subWeeks,
  addDays,
  subDays
} from 'date-fns'
import zhCN from 'date-fns/locale/zh-CN'
import TaskModal from '@/components/task/TaskModal.vue'
import TaskList from '@/components/task/TaskList.vue'
import TagFilter from '@/components/tag/TagFilter.vue'
import { NButton, NButtonGroup } from 'naive-ui'

const taskStore = useTaskStore()
const tagStore = useTagStore()
const authStore = useAuthStore()

const showTaskModal = ref(false)
const showSidePanel = ref(false)
const selectedDate = ref<Date | null>(null)
const viewMode = ref<'day' | 'week' | 'month' | 'year'>('month')
const headerRef = ref<HTMLElement | null>(null)
const calendarRef = ref<HTMLElement | null>(null)
const isScrolling = ref(false)

// Side panel form state
const sidePanelTitle = ref('')
const sidePanelDescription = ref('')
const sidePanelTime = ref('')
const sidePanelRepeat = ref('NONE')
const sidePanelSelectedTags = ref<string[]>([])

const weekDays = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']

// Time grid hours (0-23)
const hours = Array.from({ length: 24 }, (_, i) => i)

const calendarDays = computed(() => {
  const current = taskStore.currentDate

  if (taskStore.viewMode === 'day') {
    // Day view: show single day
    return [current]
  }

  if (taskStore.viewMode === 'week') {
    // Week view: show 7 days starting from start of week
    const weekStart = startOfWeek(current)
    const weekEnd = endOfWeek(current)
    return eachDayOfInterval({ start: weekStart, end: weekEnd })
  }

  // Month view: show full month grid (may show days from adjacent months)
  const monthStart = startOfMonth(current)
  const monthEnd = endOfMonth(current)
  const calStart = startOfWeek(monthStart)
  const calEnd = endOfWeek(monthEnd)
  return eachDayOfInterval({ start: calStart, end: calEnd })
})

/**
 * Get tasks for a specific date
 * @param date - The date to get tasks for
 * @returns Array of tasks for that date
 */
const tasksForDate = (date: Date) => {
  const dateStr = format(date, 'yyyy-MM-dd')
  return taskStore.filteredTasks.filter(task => task.date === dateStr)
}

/**
 * Navigate to previous period
 */
const goToPrevious = () => {
  if (taskStore.viewMode === 'month') {
    taskStore.setCurrentDate(subMonths(taskStore.currentDate, 1))
  } else if (taskStore.viewMode === 'week') {
    taskStore.setCurrentDate(subWeeks(taskStore.currentDate, 1))
  } else {
    taskStore.setCurrentDate(subDays(taskStore.currentDate, 1))
  }
  // Scroll to left after navigation
  nextTick(() => scrollToLeft())
}

/**
 * Navigate to next period
 */
const goToNext = () => {
  if (taskStore.viewMode === 'month') {
    taskStore.setCurrentDate(addMonths(taskStore.currentDate, 1))
  } else if (taskStore.viewMode === 'week') {
    taskStore.setCurrentDate(addWeeks(taskStore.currentDate, 1))
  } else {
    taskStore.setCurrentDate(addDays(taskStore.currentDate, 1))
  }
  // Scroll to left after navigation
  nextTick(() => scrollToLeft())
}

/**
 * Scroll calendar to leftmost position
 */
const scrollToLeft = () => {
  if (calendarRef.value) {
    calendarRef.value.scrollLeft = 0
  }
  if (headerRef.value) {
    headerRef.value.scrollLeft = 0
  }
}

/**
 * Handle scroll sync between header and calendar
 */
const handleScroll = (event: Event) => {
  const target = event.target as HTMLElement
  if (headerRef.value) {
    headerRef.value.scrollLeft = target.scrollLeft
  }
}

/**
 * Navigate to today
 */
const goToToday = () => {
  taskStore.setCurrentDate(new Date())
}

/**
 * Open task creation modal for a specific date
 * @param date - The date to create task for
 */
const openTaskModal = (date: Date) => {
  selectedDate.value = date
  showTaskModal.value = true
}

/**
 * Open side panel for task creation (right-click)
 * @param date - The date to create task for
 * @param event - The contextmenu event
 */
const openSidePanel = (date: Date, event: MouseEvent) => {
  event.preventDefault()
  event.stopPropagation()
  selectedDate.value = date
  showSidePanel.value = true
  sidePanelPosition.value = { x: event.clientX, y: event.clientY }
}

// Side panel position (near mouse cursor)
const sidePanelPosition = ref({ x: 0, y: 0 })

/**
 * Close side panel
 */
const closeSidePanel = () => {
  showSidePanel.value = false
  // Reset form state
  sidePanelTitle.value = ''
  sidePanelDescription.value = ''
  sidePanelTime.value = ''
  sidePanelRepeat.value = 'NONE'
  sidePanelSelectedTags.value = []
  sidePanelPosition.value = { x: 0, y: 0 }
}

/**
 * Handle click outside side panel to close it
 */
const handleClickOutside = (event: MouseEvent) => {
  const panel = document.querySelector('.side-panel')
  if (panel && !panel.contains(event.target as Node)) {
    closeSidePanel()
  }
}

// Watch for side panel visibility to add/remove click listener
watch(showSidePanel, (isVisible) => {
  if (isVisible) {
    document.addEventListener('click', handleClickOutside)
  } else {
    document.removeEventListener('click', handleClickOutside)
  }
})

/**
 * Handle ESC key to close side panel
 */
const handleKeydown = (event: KeyboardEvent) => {
  if (event.key === 'Escape' && showSidePanel.value) {
    closeSidePanel()
  }
}

onMounted(() => {
  document.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('keydown', handleKeydown)
})

/**
 * Toggle tag selection in side panel
 */
const toggleSidePanelTag = (tagId: string) => {
  const index = sidePanelSelectedTags.value.indexOf(tagId)
  if (index === -1) {
    sidePanelSelectedTags.value.push(tagId)
  } else {
    sidePanelSelectedTags.value.splice(index, 1)
  }
}

/**
 * Handle side panel form submission
 */
const handleSidePanelSubmit = async () => {
  if (!sidePanelTitle.value.trim()) {
    return
  }

  try {
    const dateStr = selectedDate.value
      ? format(selectedDate.value, 'yyyy-MM-dd')
      : ''

    await taskStore.createTask({
      title: sidePanelTitle.value,
      description: sidePanelDescription.value || undefined,
      date: dateStr,
      time: sidePanelTime.value || undefined,
      cycleType: sidePanelRepeat.value as any,
      tagIds: sidePanelSelectedTags.value
    })

    closeSidePanel()
  } catch (err) {
    console.error('Failed to create task:', err)
  }
}

/**
 * Get tasks for a specific date and hour
 */
const tasksForDateHour = (date: Date, hour: number) => {
  const dateStr = format(date, 'yyyy-MM-dd')
  return taskStore.filteredTasks.filter(task => {
    if (task.date !== dateStr) return false
    if (!task.time) return hour === 0 // Tasks without time shown at midnight
    const taskHour = parseInt(task.time.split(':')[0], 10)
    return taskHour === hour
  })
}

/**
 * Handle user logout
 */
const handleLogout = () => {
  authStore.clearAuth()
  window.location.href = '/login'
}

onMounted(async () => {
  authStore.initFromStorage()
  await tagStore.fetchTags()
  await taskStore.fetchTasks()
})
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-[#87CEEB]/10 dark:from-gray-900 dark:to-[#DDA0DD]/10">
    <!-- Header -->
    <header class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md shadow-soft sticky top-0 z-40">
      <div class="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center gap-4">
          <!-- Logo -->
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 bg-gradient-soft rounded-xl flex items-center justify-center shadow-soft">
              <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
            </div>
            <h1 class="text-xl font-heading font-bold text-gray-900 dark:text-white hidden sm:block">
              {{ format(taskStore.currentDate, 'yyyy-MM', { locale: zhCN }) }}
            </h1>
          </div>
          <div class="flex gap-2">
            <!-- Previous button with SVG icon -->
            <NButton text @click="goToPrevious" aria-label="Previous">
              <template #icon>
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                </svg>
              </template>
            </NButton>
            <!-- Today button -->
            <NButton @click="goToToday">Today</NButton>
            <!-- Next button with SVG icon -->
            <NButton text @click="goToNext" aria-label="Next">
              <template #icon>
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                </svg>
              </template>
            </NButton>
          </div>
        </div>

        <div class="flex items-center gap-4">
          <!-- View mode switcher -->
          <div class="bg-white/50 dark:bg-gray-800/50 backdrop-blur-sm rounded-xl p-1">
            <NButtonGroup>
              <NButton
                v-for="mode in ['day', 'week', 'month'] as const"
                :key="mode"
                @click="viewMode = mode; taskStore.setViewMode(mode)"
                :class="[
                  'transition-all duration-200',
                  viewMode === mode
                    ? 'bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 shadow-soft'
                    : 'bg-white/80 dark:bg-gray-800/80 text-gray-700 dark:text-gray-300 hover:bg-[#87CEEB]/20'
                ]"
              >
                {{ mode === 'day' ? 'Day' : mode === 'week' ? 'Week' : 'Month' }}
              </NButton>
            </NButtonGroup>
          </div>

          <!-- User avatar -->
          <div class="w-10 h-10 bg-gradient-to-br from-[#DDA0DD] to-[#87CEEB] rounded-full flex items-center justify-center text-white font-medium shadow-soft">
            {{ authStore.user?.email?.charAt(0).toUpperCase() || 'U' }}
          </div>

          <!-- Stats link -->
          <router-link
            to="/stats"
            class="p-2 rounded-xl text-gray-500 dark:text-gray-400 hover:bg-[#87CEEB]/20 hover:text-[#87CEEB] transition-all duration-200"
          >
            <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z" />
            </svg>
          </router-link>

          <!-- Logout button -->
          <NButton text @click="handleLogout" aria-label="Logout">
            <template #icon>
              <svg xmlns="http://www.w3.org/2000/svg" class="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
              </svg>
            </template>
          </NButton>
        </div>
      </div>
    </header>

    <!-- Main content -->
    <main class="px-4 py-6">
      <div class="flex gap-6">
        <!-- Tag filter sidebar -->
        <aside class="w-64 flex-shrink-0">
          <div class="sticky top-24">
            <TagFilter />
          </div>
        </aside>

        <!-- Calendar grid -->
        <div class="flex-1 min-w-0">
          <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl overflow-hidden border border-white/20">

            <!-- Week View: Time Grid (0-24 hours) -->
            <template v-if="taskStore.viewMode === 'week'">
              <!-- Week day headers -->
              <div class="flex border-b border-gray-100 dark:border-gray-800">
                <!-- Time column header -->
                <div class="w-16 py-3 text-center text-sm font-heading font-semibold text-gray-500 dark:text-gray-400 bg-white/40 dark:bg-gray-800/40 backdrop-blur-sm border-r border-gray-100 dark:border-gray-800">
                  Time
                </div>
                <!-- Day columns -->
                <div
                  v-for="day in calendarDays"
                  :key="day.toISOString()"
                  class="flex-1 py-3 text-center text-sm font-heading font-semibold text-gray-500 dark:text-gray-400 bg-white/40 dark:bg-gray-800/40 backdrop-blur-sm border-r border-gray-100 dark:border-gray-800 last:border-r-0"
                >
                  <div>{{ format(day, 'EEE', { locale: zhCN }) }}</div>
                  <div
                    :class="[
                      'mt-1 mx-auto inline-flex items-center justify-center',
                      isSameDay(day, new Date())
                        ? 'bg-gradient-soft text-white rounded-full w-7 h-7 shadow-soft'
                        : ''
                    ]"
                  >
                    {{ format(day, 'd') }}
                  </div>
                </div>
              </div>

              <!-- Time grid body -->
              <div class="flex max-h-[calc(100vh-220px)] overflow-y-auto">
                <!-- Time column -->
                <div class="w-16 flex-shrink-0">
                  <div
                    v-for="hour in hours"
                    :key="hour"
                    class="h-12 border-b border-r border-gray-100 dark:border-gray-800 text-xs text-gray-400 dark:text-gray-500 text-right pr-2 pt-1"
                  >
                    {{ hour.toString().padStart(2, '0') }}:00
                  </div>
                </div>

                <!-- Day columns with tasks -->
                <div
                  v-for="day in calendarDays"
                  :key="day.toISOString()"
                  class="flex-1 relative border-r border-gray-100 dark:border-gray-800 last:border-r-0"
                >
                  <!-- Hour grid lines -->
                  <div
                    v-for="hour in hours"
                    :key="hour"
                    class="h-12 border-b border-gray-50 dark:border-gray-800 hover:bg-[#87CEEB]/5 cursor-pointer transition-colors duration-150"
                    @contextmenu="openSidePanel(day, $event)"
                  />
                  <!-- Task cards positioned by hour -->
                  <div
                    v-for="task in tasksForDate(day)"
                    :key="task.id"
                    class="absolute left-1 right-1 px-2 py-1 rounded-lg text-xs cursor-pointer hover:shadow-md transition-all duration-200 z-10"
                    :class="[
                      task.isCompleted
                        ? 'bg-[#90EE90]/50 text-green-700 dark:text-green-400 line-through'
                        : 'bg-[#87CEEB]/30 text-blue-700 dark:text-blue-400'
                    ]"
                    :style="task.time ? { top: `${parseInt(task.time.split(':')[0]) * 48}px` } : { top: '4px' }"
                    :title="task.time ? `${task.title} (${task.time})` : task.title"
                  >
                    <div class="truncate font-medium">{{ task.title }}</div>
                    <div v-if="task.time" class="text-[10px] opacity-75">{{ task.time }}</div>
                  </div>
                </div>
              </div>
            </template>

            <!-- Day View: Time Grid (0-24 hours) for single day -->
            <template v-else-if="taskStore.viewMode === 'day'">
              <!-- Day header -->
              <div class="flex border-b border-gray-100 dark:border-gray-800">
                <!-- Time column header -->
                <div class="w-16 py-3 text-center text-sm font-heading font-semibold text-gray-500 dark:text-gray-400 bg-white/40 dark:bg-gray-800/40 backdrop-blur-sm border-r border-gray-100 dark:border-gray-800">
                  Time
                </div>
                <!-- Single day column -->
                <div class="flex-1 py-3 text-center text-sm font-heading font-semibold text-gray-500 dark:text-gray-400 bg-white/40 dark:bg-gray-800/40 backdrop-blur-sm">
                  <div>{{ format(taskStore.currentDate, 'EEEE', { locale: zhCN }) }}</div>
                  <div
                    :class="[
                      'mt-1 mx-auto inline-flex items-center justify-center',
                      isSameDay(taskStore.currentDate, new Date())
                        ? 'bg-gradient-soft text-white rounded-full w-7 h-7 shadow-soft'
                        : ''
                    ]"
                  >
                    {{ format(taskStore.currentDate, 'd') }}
                  </div>
                </div>
              </div>

              <!-- Time grid body -->
              <div class="flex max-h-[calc(100vh-220px)] overflow-y-auto">
                <!-- Time column -->
                <div class="w-16 flex-shrink-0">
                  <div
                    v-for="hour in hours"
                    :key="hour"
                    class="h-12 border-b border-r border-gray-100 dark:border-gray-800 text-xs text-gray-400 dark:text-gray-500 text-right pr-2 pt-1"
                  >
                    {{ hour.toString().padStart(2, '0') }}:00
                  </div>
                </div>

                <!-- Single day column with tasks -->
                <div class="flex-1 relative border-r border-gray-100 dark:border-gray-800 last:border-r-0">
                  <!-- Hour grid lines -->
                  <div
                    v-for="hour in hours"
                    :key="hour"
                    class="h-12 border-b border-gray-50 dark:border-gray-800 hover:bg-[#87CEEB]/5 cursor-pointer transition-colors duration-150"
                    @contextmenu="openSidePanel(taskStore.currentDate, $event)"
                  />
                  <!-- Task cards positioned by hour -->
                  <div
                    v-for="task in tasksForDate(taskStore.currentDate)"
                    :key="task.id"
                    class="absolute left-1 right-1 px-2 py-1 rounded-lg text-xs cursor-pointer hover:shadow-md transition-all duration-200 z-10"
                    :class="[
                      task.isCompleted
                        ? 'bg-[#90EE90]/50 text-green-700 dark:text-green-400 line-through'
                        : 'bg-[#87CEEB]/30 text-blue-700 dark:text-blue-400'
                    ]"
                    :style="task.time ? { top: `${parseInt(task.time.split(':')[0]) * 48}px` } : { top: '4px' }"
                    :title="task.time ? `${task.title} (${task.time})` : task.title"
                  >
                    <div class="truncate font-medium">{{ task.title }}</div>
                    <div v-if="task.time" class="text-[10px] opacity-75">{{ task.time }}</div>
                  </div>
                </div>
              </div>
            </template>

            <!-- Month View: Grid layout (no scroll) -->
            <template v-else>
              <!-- Week day headers -->
              <div class="grid grid-cols-7">
                <div
                  v-for="day in weekDays"
                  :key="day"
                  class="py-3 text-center text-sm font-heading font-semibold text-gray-500 dark:text-gray-400 bg-white/40 dark:bg-gray-800/40 backdrop-blur-sm border-b border-gray-100 dark:border-gray-700"
                >
                  {{ day }}
                </div>
              </div>

              <!-- Calendar days grid -->
              <div class="grid grid-cols-7 max-h-[calc(100vh-220px)] overflow-y-auto">
                <div
                  v-for="day in calendarDays"
                  :key="day.toISOString()"
                  @contextmenu="openSidePanel(day, $event)"
                  :class="[
                    'min-h-28 p-3 border-b border-r border-gray-100 dark:border-gray-800 cursor-pointer hover:bg-gradient-to-br hover:from-[#87CEEB]/20 hover:to-[#DDA0DD]/20 dark:hover:from-[#87CEEB]/10 dark:hover:to-[#DDA0DD]/10 transition-all duration-300 hover:shadow-soft-lg hover:scale-[1.02] transform-gpu',
                    !isSameMonth(day, taskStore.currentDate) && 'bg-gray-50/50 dark:bg-gray-900/50'
                  ]"
                >
                  <!-- Day number -->
                  <div
                    :class="[
                      'text-sm font-medium mb-2 inline-flex items-center justify-center transition-all duration-200',
                      isSameDay(day, new Date())
                        ? 'bg-gradient-soft text-white rounded-full w-7 h-7 shadow-soft'
                        : isSameMonth(day, taskStore.currentDate)
                          ? 'text-gray-900 dark:text-white hover:bg-[#87CEEB]/20 rounded-full w-7 h-7'
                          : 'text-gray-400 dark:text-gray-600'
                    ]"
                  >
                    {{ format(day, 'd') }}
                  </div>
                  <!-- Task pills -->
                  <div class="space-y-1.5">
                    <div
                      v-for="task in tasksForDate(day).slice(0, 3)"
                      :key="task.id"
                      :class="[
                        'text-xs px-2 py-1 rounded-lg truncate transition-all duration-200 cursor-pointer hover:scale-105 transform-gpu',
                        task.isCompleted
                          ? 'bg-[#90EE90]/30 text-green-700 dark:text-green-400 line-through hover:bg-[#90EE90]/50'
                          : 'bg-[#87CEEB]/20 text-blue-700 dark:text-blue-400 hover:bg-[#87CEEB]/40'
                      ]"
                    >
                      {{ task.title }}
                    </div>
                    <div
                      v-if="tasksForDate(day).length > 3"
                      class="text-xs text-gray-400 dark:text-gray-600 font-medium px-2 hover:text-[#87CEEB] transition-colors duration-200"
                    >
                      +{{ tasksForDate(day).length - 3 }} more
                    </div>
                  </div>
                </div>
              </div>
            </template>

          </div>
        </div>
      </div>
    </main>

    <!-- Task modal -->
    <TaskModal
      :show="showTaskModal"
      :date="selectedDate"
      @close="showTaskModal = false"
    />

    <!-- Side Panel for right-click task creation -->
    <Transition name="slide">
      <div
        v-if="showSidePanel"
        class="fixed z-50"
        :style="{ left: `${sidePanelPosition.x}px`, top: `${sidePanelPosition.y}px` }"
      >
        <!-- Panel -->
        <div class="side-panel w-96 bg-white/95 dark:bg-gray-800/95 backdrop-blur-md shadow-soft-xl rounded-2xl animate-slide-in border border-white/20">
          <div class="p-6">
            <!-- Header -->
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-xl font-heading font-bold text-gray-900 dark:text-white">
                New Task
              </h2>
              <button
                @click="closeSidePanel"
                class="p-2 rounded-xl hover:bg-gray-100 dark:hover:bg-gray-700 transition-colors duration-200"
              >
                <svg class="w-5 h-5 text-gray-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                </svg>
              </button>
            </div>

            <!-- Selected date display -->
            <div class="mb-4 text-sm text-[#87CEEB] font-medium">
              {{ selectedDate ? format(selectedDate, 'EEEE, MMMM d, yyyy') : '' }}
            </div>

            <!-- Simple task form -->
            <form @submit.prevent="handleSidePanelSubmit" class="space-y-4">
              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Title</label>
                <input
                  v-model="sidePanelTitle"
                  type="text"
                  placeholder="Task title"
                  class="w-full px-4 py-3 rounded-xl border border-gray-200 dark:border-gray-700 bg-white/50 dark:bg-gray-700/50 text-gray-900 dark:text-white placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-[#87CEEB] focus:border-transparent transition-all duration-200"
                />
              </div>

              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Description</label>
                <textarea
                  v-model="sidePanelDescription"
                  rows="3"
                  placeholder="Optional description"
                  class="w-full px-4 py-3 rounded-xl border border-gray-200 dark:border-gray-700 bg-white/50 dark:bg-gray-700/50 text-gray-900 dark:text-white placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-[#87CEEB] focus:border-transparent transition-all duration-200 resize-none"
                />
              </div>

              <div class="grid grid-cols-2 gap-4">
                <div>
                  <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Time</label>
                  <input
                    v-model="sidePanelTime"
                    type="time"
                    class="w-full px-4 py-3 rounded-xl border border-gray-200 dark:border-gray-700 bg-white/50 dark:bg-gray-700/50 text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#87CEEB] focus:border-transparent transition-all duration-200"
                  />
                </div>
                <div>
                  <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Repeat</label>
                  <select
                    v-model="sidePanelRepeat"
                    class="w-full px-4 py-3 rounded-xl border border-gray-200 dark:border-gray-700 bg-white/50 dark:bg-gray-700/50 text-gray-900 dark:text-white focus:outline-none focus:ring-2 focus:ring-[#87CEEB] focus:border-transparent transition-all duration-200"
                  >
                    <option value="NONE">No repeat</option>
                    <option value="DAILY">Daily</option>
                    <option value="WEEKLY">Weekly</option>
                    <option value="MONTHLY">Monthly</option>
                    <option value="YEARLY">Yearly</option>
                  </select>
                </div>
              </div>

              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Tags</label>
                <div class="flex flex-wrap gap-2">
                  <span
                    v-for="tag in tagStore.tags"
                    :key="tag.id"
                    @click="toggleSidePanelTag(tag.id)"
                    :class="[
                      'px-3 py-1 text-sm rounded-full cursor-pointer transition-all duration-200',
                      sidePanelSelectedTags.includes(tag.id)
                        ? 'ring-2 ring-offset-1'
                        : 'hover:opacity-80'
                    ]"
                    :style="{
                      backgroundColor: tag.color + '20',
                      color: tag.color,
                      borderColor: tag.color,
                      ringColor: tag.color
                    }"
                  >
                    {{ tag.name }}
                  </span>
                </div>
              </div>

              <!-- Action buttons -->
              <div class="flex gap-3 pt-4">
                <button
                  type="button"
                  @click="closeSidePanel"
                  class="flex-1 px-4 py-3 rounded-xl border border-gray-200 dark:border-gray-700 text-gray-700 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors duration-200"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  class="flex-1 px-4 py-3 rounded-xl bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white hover:opacity-90 transition-opacity duration-200"
                >
                  Save
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.slide-enter-active,
.slide-leave-active {
  transition: opacity 0.3s ease;
}

.slide-enter-active .animate-slide-in,
.slide-leave-active .animate-slide-in {
  transition: transform 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
}

.slide-enter-from .animate-slide-in,
.slide-leave-to .animate-slide-in {
  transform: translateX(100%);
}
</style>