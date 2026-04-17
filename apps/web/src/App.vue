<script setup lang="ts">
import { RouterView } from 'vue-router'
import { NConfigProvider, NMessageProvider, darkTheme } from 'naive-ui'
import { ref, computed } from 'vue'

const isDark = ref(false)
const theme = computed(() => isDark.value ? darkTheme : undefined)
</script>

<template>
  <NConfigProvider :theme="theme">
    <NMessageProvider>
      <RouterView />
    </NMessageProvider>
  </NConfigProvider>
</template>