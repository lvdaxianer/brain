<script setup lang="ts">
/**
 * NoteView - Notes page view component
 * Main entry point for the notes feature
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { NoteList } from '@/components/note'
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-[#87CEEB]/10 dark:from-gray-900 dark:to-[#DDA0DD]/10">
    <!-- Fixed header -->
    <header class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md shadow-soft sticky top-0 z-10">
      <div class="max-w-7xl mx-auto px-4 py-4">
        <h1 class="text-2xl font-heading font-bold text-gray-900 dark:text-white">
          Notes
        </h1>
      </div>
    </header>

    <!-- Main content area -->
    <main class="max-w-4xl mx-auto px-4 py-6">
      <NoteList />
    </main>
  </div>
</template>
