<script setup lang="ts">
/**
 * TagFilter Component
 * Displays filterable tag list for task filtering
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref } from 'vue'
import { useTagStore } from '@/stores/tag'
import { useTaskStore } from '@/stores/task'
import {
  NTag,
  NButton,
  NInput,
  NColorPicker,
  NSpace,
  NEmpty
} from 'naive-ui'

const tagStore = useTagStore()
const taskStore = useTaskStore()

// Tag creation state
const showAddForm = ref(false)
const newTagName = ref('')
const newTagColor = ref('#87CEEB')
const isCreating = ref(false)

const presetColors = [
  '#87CEEB',
  '#DDA0DD',
  '#90EE90',
  '#FFB6C1',
  '#F0E68C',
  '#FFB347',
]

/**
 * Toggle tag filter selection
 */
const handleTagClick = (tagId: string) => {
  const tag = tagStore.tags.find(t => t.id === tagId)
  if (tag) {
    taskStore.toggleTagFilter(tag)
  }
}

/**
 * Check if tag is currently selected
 */
const isSelected = (tagId: string) => {
  return taskStore.selectedTags.some(t => t.id === tagId)
}

/**
 * Create a new tag
 */
const handleCreateTag = async () => {
  if (!newTagName.value.trim()) return

  isCreating.value = true
  try {
    await tagStore.createTag(newTagName.value.trim(), newTagColor.value)
    newTagName.value = ''
    newTagColor.value = '#87CEEB'
    showAddForm.value = false
  } catch (e) {
    console.error('Failed to create tag:', e)
  } finally {
    isCreating.value = false
  }
}

/**
 * Cancel tag creation
 */
const cancelCreate = () => {
  newTagName.value = ''
  newTagColor.value = '#87CEEB'
  showAddForm.value = false
}
</script>

<template>
  <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-2xl shadow-soft-xl p-4 border border-white/20">
    <div class="flex items-center justify-between mb-4">
      <h3 class="font-semibold text-gray-900 dark:text-white">
        Tags
      </h3>
      <NSpace :size="8">
        <NButton
          v-if="taskStore.selectedTags.length > 0"
          text
          size="small"
          @click="taskStore.clearTagFilter()"
        >
          Clear
        </NButton>
        <NButton
          text
          size="small"
          @click="showAddForm = !showAddForm"
          class="hover:text-[#87CEEB] transition-colors duration-200"
        >
          <template #icon>
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
            </svg>
          </template>
        </NButton>
      </NSpace>
    </div>

    <!-- Add tag form -->
    <div v-if="showAddForm" class="mb-4 p-4 bg-white/60 dark:bg-gray-900/60 backdrop-blur-sm rounded-xl border border-white/20 transition-all duration-300">
      <NInput
        v-model:value="newTagName"
        placeholder="Tag name"
        size="small"
        class="mb-3"
        @keyup.enter="handleCreateTag"
        @keyup.esc="cancelCreate"
      />
      <div class="flex items-center gap-2 mb-3">
        <span class="text-xs text-gray-500 dark:text-gray-400">Color:</span>
        <div class="flex gap-2">
          <button
            v-for="color in presetColors"
            :key="color"
            @click="newTagColor = color"
            :class="[
              'w-6 h-6 rounded-full transition-all duration-200 cursor-pointer hover:scale-110',
              newTagColor === color ? 'ring-2 ring-offset-2 ring-[#87CEEB] scale-110' : ''
            ]"
            :style="{ backgroundColor: color }"
          />
        </div>
      </div>
      <NSpace :size="8">
        <NButton
          size="small"
          :disabled="!newTagName.trim() || isCreating"
          :loading="isCreating"
          @click="handleCreateTag"
          class="bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90"
        >
          Create
        </NButton>
        <NButton
          size="small"
          @click="cancelCreate"
        >
          Cancel
        </NButton>
      </NSpace>
    </div>

    <!-- Empty state -->
    <NEmpty v-if="tagStore.tags.length === 0 && !showAddForm" description="No tags yet" />

    <!-- Tag list -->
    <div class="space-y-2">
      <div
        v-for="tag in tagStore.tags"
        :key="tag.id"
        @click="handleTagClick(tag.id)"
        :class="[
          'w-full flex items-center gap-3 px-4 py-3 rounded-xl text-sm transition-all duration-200 cursor-pointer',
          isSelected(tag.id)
            ? 'bg-gradient-to-r from-[#87CEEB]/20 to-[#DDA0DD]/20 text-[#87CEEB] shadow-soft'
            : 'hover:bg-white/60 dark:hover:bg-gray-700/60 text-gray-700 dark:text-gray-300'
        ]"
      >
        <span
          class="w-3 h-3 rounded-full flex-shrink-0 shadow-sm"
          :style="{ backgroundColor: tag.color }"
        />
        <span class="flex-1 text-left truncate">{{ tag.name }}</span>
        <svg
          v-if="isSelected(tag.id)"
          class="w-4 h-4 text-[#87CEEB]"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
        </svg>
      </div>
    </div>
  </div>
</template>
