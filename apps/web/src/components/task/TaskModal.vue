<script setup lang="ts">
/**
 * TaskModal Component
 * Modal dialog for creating and editing tasks
 *
 * @description
 * This component provides a full-featured task creation/editing form:
 * - Title and description input
 * - Date and time selection
 * - Recurring task support (daily, weekly, monthly, yearly, custom cron)
 * - Reminder configuration (days in advance)
 * - Tag association
 * - Form validation with error handling
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref, computed, watch } from 'vue'
import { format } from 'date-fns'
import { useTaskStore } from '@/stores/task'
import { useTagStore } from '@/stores/tag'
import type { Task, CreateTaskRequest, CycleType } from '@/types'
import BaseModal from '@/components/ui/BaseModal.vue'
import {
  NInput,
  NInputNumber,
  NSelect,
  NDatePicker,
  NButton,
  NTag,
  NSpace,
  NAlert
} from 'naive-ui'

// ============================================================
// Props & Emits
// ============================================================

const props = defineProps<{
  /** Whether modal is visible */
  show: boolean
  /** Pre-selected date when creating a new task */
  date: Date | null
  /** Existing task to edit (undefined for new task creation) */
  task?: Task
}>()

const emit = defineEmits<{
  /** Event emitted when modal should be closed */
  close: []
}>()

// ============================================================
// Stores
// ============================================================

const taskStore = useTaskStore()
const tagStore = useTagStore()

// ============================================================
// Form State
// ============================================================

/** Task title (required) */
const title = ref('')

/** Task description (optional) */
const description = ref('')

/** Task due date timestamp */
const dateTimestamp = ref<number | null>(null)

/** Task due time in HH:mm format */
const time = ref('')

/** Recurrence pattern type */
const cycleType = ref<CycleType>('NONE')

/** Custom cron expression (when cycleType is CRON) */
const cycleValue = ref('')

/** Number of days before due date to send reminder */
const remindDays = ref<number | null>(null)

/** Array of selected tag IDs */
const selectedTagIds = ref<string[]>([])

/** Loading state during form submission */
const loading = ref(false)

/** Error message to display */
const error = ref('')

// ============================================================
// Computed
// ============================================================

/** Whether modal is in edit mode (has existing task) */
const isEditing = computed(() => !!props.task)

/** Dynamic modal title based on mode */
const modalTitle = computed(() => isEditing.value ? 'Edit Task' : 'New Task')

// ============================================================
// Cycle Type Options
// ============================================================

/** Available recurrence options */
const cycleTypes = [
  { value: 'NONE', label: 'No repeat' },
  { value: 'DAILY', label: 'Daily' },
  { value: 'WEEKLY', label: 'Weekly' },
  { value: 'MONTHLY', label: 'Monthly' },
  { value: 'YEARLY', label: 'Yearly' },
  { value: 'CRON', label: 'Custom' }
]

/** Tag options for select */
const tagOptions = computed(() =>
  tagStore.tags.map(tag => ({
    label: tag.name,
    value: tag.id,
    color: tag.color
  }))
)

// ============================================================
// Watchers
// ============================================================

/**
 * Initialize date from props
 */
watch(() => props.date, (newDate) => {
  if (newDate) {
    dateTimestamp.value = newDate.getTime()
  }
}, { immediate: true })

/**
 * Populate form fields when editing an existing task
 */
watch(() => props.task, (task) => {
  if (task) {
    title.value = task.title
    description.value = task.description || ''
    dateTimestamp.value = task.date ? new Date(task.date).getTime() : null
    time.value = task.time || ''
    cycleType.value = task.cycleType
    cycleValue.value = task.cycleValue || ''
    remindDays.value = task.remindDays ?? null
    selectedTagIds.value = task.tags.map(t => t.id)
  }
}, { immediate: true })

// ============================================================
// Event Handlers
// ============================================================

/**
 * Handle form submission
 */
const handleSubmit = async () => {
  if (!title.value.trim()) {
    error.value = 'Title is required'
    return
  }

  loading.value = true
  error.value = ''

  try {
    const dateStr = dateTimestamp.value
      ? format(new Date(dateTimestamp.value), 'yyyy-MM-dd')
      : ''

    const data: CreateTaskRequest = {
      title: title.value,
      description: description.value || undefined,
      date: dateStr,
      time: time.value || undefined,
      cycleType: cycleType.value,
      cycleValue: cycleType.value === 'CRON' ? cycleValue.value : undefined,
      remindDays: remindDays.value ?? undefined,
      tagIds: selectedTagIds.value
    }

    if (isEditing.value && props.task) {
      await taskStore.updateTask(props.task.id, data)
    } else {
      await taskStore.createTask(data)
    }

    emit('close')
  } catch (err) {
    const errorMessage = err instanceof Error ? err.message : 'Failed to save task'
    error.value = errorMessage
  } finally {
    loading.value = false
  }
}

/**
 * Toggle tag selection
 */
const toggleTag = (tagId: string) => {
  const index = selectedTagIds.value.indexOf(tagId)
  if (index === -1) {
    selectedTagIds.value.push(tagId)
  } else {
    selectedTagIds.value.splice(index, 1)
  }
}
</script>

<template>
  <BaseModal
    :show="show"
    :title="modalTitle"
    :close-on-overlay="true"
    size="medium"
    @close="emit('close')"
  >
    <NAlert v-if="error" type="error" :show-icon="true" class="mb-4">
      {{ error }}
    </NAlert>

    <NSpace vertical :size="16">
      <!-- Title -->
      <div>
        <label class="text-sm font-medium mb-1 block">Title *</label>
        <NInput
          v-model:value="title"
          placeholder="Task title"
          :disabled="loading"
        />
      </div>

      <!-- Description -->
      <div>
        <label class="text-sm font-medium mb-1 block">Description</label>
        <NInput
          v-model:value="description"
          type="textarea"
          :rows="2"
          placeholder="Optional description"
          :disabled="loading"
        />
      </div>

      <!-- Date and Time -->
      <div class="grid grid-cols-2 gap-4">
        <div>
          <label class="text-sm font-medium mb-1 block">Date</label>
          <NDatePicker
            v-model:value="dateTimestamp"
            type="date"
            style="width: 100%"
            :disabled="loading"
          />
        </div>
        <div>
          <label class="text-sm font-medium mb-1 block">Time</label>
          <NInput
            v-model:value="time"
            type="time"
            placeholder="Select time"
            :disabled="loading"
          />
        </div>
      </div>

      <!-- Repeat -->
      <div>
        <label class="text-sm font-medium mb-1 block">Repeat</label>
        <NSelect
          v-model:value="cycleType"
          :options="cycleTypes"
          :disabled="loading"
        />
      </div>

      <!-- Cron Expression -->
      <div v-if="cycleType === 'CRON'">
        <label class="text-sm font-medium mb-1 block">Cron Expression</label>
        <NInput
          v-model:value="cycleValue"
          placeholder="0 0 * * *"
          :disabled="loading"
        />
      </div>

      <!-- Reminder -->
      <div>
        <label class="text-sm font-medium mb-1 block">Remind (days in advance)</label>
        <NInputNumber
          v-model:value="remindDays"
          :min="0"
          placeholder="0 = no reminder"
          style="width: 100%"
          :disabled="loading"
        />
      </div>

      <!-- Tags -->
      <div>
        <label class="text-sm font-medium mb-1 block">Tags</label>
        <div class="flex flex-wrap gap-2">
          <NTag
            v-for="tag in tagStore.tags"
            :key="tag.id"
            :bordered="true"
            :checkable="true"
            :checked="selectedTagIds.includes(tag.id)"
            :color="{
              color: selectedTagIds.includes(tag.id) ? tag.color + '20' : 'transparent',
              borderColor: tag.color,
              textColor: selectedTagIds.includes(tag.id) ? tag.color : undefined
            }"
            @click="toggleTag(tag.id)"
            class="cursor-pointer"
          >
            {{ tag.name }}
          </NTag>
        </div>
      </div>

      <!-- Action Buttons -->
      <div class="flex gap-3 pt-4">
        <NButton
          type="default"
          :disabled="loading"
          @click="emit('close')"
          style="flex: 1"
        >
          Cancel
        </NButton>
        <NButton
          :loading="loading"
          @click="handleSubmit"
          style="flex: 1"
          class="bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90"
        >
          {{ loading ? 'Saving...' : 'Save' }}
        </NButton>
      </div>
    </NSpace>
  </BaseModal>
</template>
