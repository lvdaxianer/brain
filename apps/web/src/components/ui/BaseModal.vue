<script setup lang="ts">
/**
 * BaseModal Component
 * Reusable modal dialog using Naive UI
 *
 * @description
 * A flexible modal component that wraps Naive UI's NModal:
 * - Dark overlay backdrop
 * - Centered content container
 * - Close button and click-outside-to-close support
 * - Slot-based content for customization
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { NModal } from 'naive-ui'

// ============================================================
// Props & Emits
// ============================================================

const props = defineProps<{
  /** Modal title displayed in header */
  title: string
  /** Whether to close modal when clicking outside */
  closeOnOverlay?: boolean
  /** Size preset for the modal */
  size?: 'small' | 'medium' | 'large' | 'huge'
  /** Whether modal is visible */
  show: boolean
}>()

const emit = defineEmits<{
  /** Event emitted when modal should be closed */
  close: []
}>()

// ============================================================
// Computed
// ============================================================

const sizeMap = {
  small: 'small',
  medium: 'medium',
  large: 'large',
  huge: 'huge'
}
</script>

<template>
  <NModal
    :show="show"
    :mask-closable="closeOnOverlay !== false"
    :close-on-esc="true"
    :size="sizeMap[size || 'medium']"
    preset="card"
    :title="title"
    :bordered="false"
    :segmented="{ content: true, footer: true }"
    @update:show="(val: boolean) => !val && emit('close')"
  >
    <slot />
  </NModal>
</template>
