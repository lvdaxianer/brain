<script setup lang="ts">
/**
 * StatsView - Statistics dashboard page
 * Displays task completion metrics and visualizations
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref, onMounted, computed } from 'vue'
import { useTaskStore } from '@/stores/task'
import { format, startOfMonth, endOfMonth, subMonths, eachDayOfInterval } from 'date-fns'
import TaskList from '@/components/task/TaskList.vue'
import {
  NButton,
  NButtonGroup,
  NStatistic,
  NProgress,
  NSpace,
  NEmpty
} from 'naive-ui'

const taskStore = useTaskStore()

const selectedPeriod = ref<'week' | 'month' | 'year'>('month')

const periodDates = computed(() => {
  const now = new Date()
  if (selectedPeriod.value === 'week') {
    return { start: startOfMonth(now), end: endOfMonth(now) }
  } else if (selectedPeriod.value === 'month') {
    return { start: subMonths(now, 1), end: now }
  }
  return { start: subMonths(now, 12), end: now }
})

const completionRate = computed(() => {
  const tasks = taskStore.tasks
  if (tasks.length === 0) return 0
  const completed = tasks.filter(t => t.isCompleted).length
  return Math.round((completed / tasks.length) * 100)
})

const tagDistribution = computed(() => {
  const distribution: Record<string, { count: number; color: string; name: string }> = {}

  taskStore.tasks.forEach(task => {
    if (task.tags.length === 0) {
      if (!distribution['untagged']) {
        distribution['untagged'] = { count: 0, color: '#9CA3AF', name: 'Untagged' }
      }
      distribution['untagged'].count++
    } else {
      task.tags.forEach(tag => {
        if (!distribution[tag.id]) {
          distribution[tag.id] = { count: 0, color: tag.color, name: tag.name }
        }
        distribution[tag.id].count++
      })
    }
  })

  return Object.values(distribution).sort((a, b) => b.count - a.count)
})

const dailyCompletion = computed(() => {
  const days = eachDayOfInterval(periodDates.value)
  return days.map(day => {
    const dayTasks = taskStore.tasks.filter(t => t.date === format(day, 'yyyy-MM-dd'))
    const completed = dayTasks.filter(t => t.isCompleted).length
    const total = dayTasks.length
    return {
      date: day,
      rate: total > 0 ? Math.round((completed / total) * 100) : 0,
      completed,
      total
    }
  })
})

const maxDailyRate = computed(() => {
  return Math.max(...dailyCompletion.value.map(d => d.rate), 1)
})

const completedTasks = computed(() => taskStore.tasks.filter(t => t.isCompleted).length)
const pendingTasks = computed(() => taskStore.tasks.filter(t => !t.isCompleted).length)

onMounted(async () => {
  await taskStore.fetchTasks()
})
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-[#87CEEB]/10 dark:from-gray-900 dark:to-[#DDA0DD]/10 p-6">
    <div class="max-w-6xl mx-auto">
      <!-- Header with back link -->
      <div class="flex items-center gap-4 mb-6">
        <router-link
          to="/"
          class="flex items-center gap-2 text-gray-600 dark:text-gray-400 hover:text-[#87CEEB] dark:hover:text-[#DDA0DD] transition-colors duration-200"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Back to Calendar
        </router-link>
      </div>
      <h1 class="text-3xl font-heading font-bold text-gray-900 dark:text-white mb-6">
        Statistics
      </h1>

      <!-- Period selector -->
      <NButtonGroup class="mb-6 bg-white/50 dark:bg-gray-800/50 backdrop-blur-sm rounded-xl p-1">
        <NButton
          v-for="period in ['week', 'month', 'year'] as const"
          :key="period"
          @click="selectedPeriod = period"
          :class="[
            'transition-all duration-200',
            selectedPeriod === period
              ? 'bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 shadow-soft'
              : 'bg-white/80 dark:bg-gray-800/80 text-gray-700 dark:text-gray-300 hover:bg-[#87CEEB]/20'
          ]"
        >
          {{ period === 'week' ? 'This Week' : period === 'month' ? 'This Month' : 'This Year' }}
        </NButton>
      </NButtonGroup>

      <!-- Stat cards row -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <!-- Completion rate card -->
        <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 border border-white/20 hover:shadow-soft-lg transition-all duration-300 hover:scale-[1.02] transform-gpu cursor-pointer">
          <NStatistic label="Completion Rate" :value="completionRate + '%'">
            <template #default>
              <div class="text-sm text-gray-500 dark:text-gray-400 mt-1">
                ({{ completedTasks }}/{{ taskStore.tasks.length }})
              </div>
            </template>
          </NStatistic>
          <NProgress
            type="line"
            :percentage="completionRate"
            :height="8"
            :border-radius="4"
            gradient-color="#87CEEB"
            class="mt-3"
          />
        </div>

        <!-- Total tasks card -->
        <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 border border-white/20 hover:shadow-soft-lg transition-all duration-300 hover:scale-[1.02] transform-gpu cursor-pointer">
          <NStatistic label="Total Tasks" :value="taskStore.tasks.length" />
          <NSpace class="mt-2" :size="16">
            <span class="text-green-600 dark:text-green-400 flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
              </svg>
              {{ completedTasks }} completed
            </span>
            <span class="text-orange-500 flex items-center gap-1">
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
              {{ pendingTasks }} pending
            </span>
          </NSpace>
        </div>

        <!-- Total tags card -->
        <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 border border-white/20 hover:shadow-soft-lg transition-all duration-300 hover:scale-[1.02] transform-gpu cursor-pointer">
          <NStatistic label="Total Tags Used" :value="tagDistribution.length" />
        </div>
      </div>

      <!-- Charts row -->
      <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <!-- Daily completion chart -->
        <div class="lg:col-span-2 bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 border border-white/20">
          <h3 class="text-lg font-semibold font-heading mb-4">Daily Completion Rate</h3>
          <div class="h-48 flex items-end gap-1">
            <div
              v-for="(day, index) in dailyCompletion"
              :key="index"
              class="flex-1 flex flex-col items-center gap-1"
            >
              <div
                class="w-full rounded-t-lg transition-all duration-300 hover:opacity-80 hover:scale-y-105 transform-gpu cursor-pointer"
                style="background: linear-gradient(180deg, #87CEEB, #DDA0DD);"
                :style="{ height: (day.rate / 100) * 160 + 'px', minHeight: day.total > 0 ? '4px' : '0' }"
                :title="`${format(day.date, 'MM/dd')}: ${day.rate}% (${day.completed}/${day.total})`"
              />
              <span class="text-xs text-gray-500 dark:text-gray-400 transform -rotate-45 origin-top-left">
                {{ format(day.date, 'MM/dd') }}
              </span>
            </div>
          </div>
        </div>

        <!-- Tag distribution chart -->
        <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-6 border border-white/20">
          <h3 class="text-lg font-semibold font-heading mb-4">Tag Distribution</h3>
          <NEmpty v-if="tagDistribution.length === 0" description="No tasks yet" />
          <div v-else class="space-y-3">
            <div
              v-for="tag in tagDistribution"
              :key="tag.name"
              class="flex items-center gap-3 p-2 rounded-xl hover:bg-[#87CEEB]/10 dark:hover:bg-[#DDA0DD]/10 transition-all duration-200 cursor-pointer"
            >
              <span
                class="w-3 h-3 rounded-full flex-shrink-0 shadow-sm"
                :style="{ backgroundColor: tag.color }"
              />
              <span class="flex-1 text-sm text-gray-700 dark:text-gray-300 truncate">
                {{ tag.name }}
              </span>
              <span class="text-sm font-medium text-gray-900 dark:text-white">
                {{ tag.count }}
              </span>
              <div class="w-20 h-2 bg-gray-100 dark:bg-gray-700 rounded-full overflow-hidden">
                <div
                  class="h-full rounded-full transition-all duration-300"
                  :style="{ width: (tag.count / taskStore.tasks.length) * 100 + '%', backgroundColor: tag.color }"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
