<script setup lang="ts">
/**
 * RegisterView - User registration page
 * Split-screen layout with brand section and registration form
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NCard,
  NSpace,
  NAlert
} from 'naive-ui'

const router = useRouter()
const authStore = useAuthStore()

const email = ref('')
const password = ref('')
const confirmPassword = ref('')
const error = ref('')
const loading = ref(false)

/**
 * Handle registration form submission
 */
const handleSubmit = async () => {
  error.value = ''

  if (password.value !== confirmPassword.value) {
    error.value = 'Passwords do not match'
    return
  }

  if (password.value.length < 6) {
    error.value = 'Password must be at least 6 characters'
    return
  }

  loading.value = true

  try {
    const response = await authApi.register({ email: email.value, password: password.value })
    authStore.setAuth(response)
    router.push('/')
  } catch (e: any) {
    error.value = e.response?.data?.message || 'Registration failed'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="min-h-screen flex">
    <!-- Left Brand Section - Hidden on mobile -->
    <div class="hidden lg:flex lg:w-2/5 bg-gradient-to-br from-[#90EE90] via-[#87CEEB] to-[#DDA0DD] flex-col justify-center items-center p-12 relative overflow-hidden">
      <!-- Decorative circles -->
      <div class="absolute top-20 left-10 w-32 h-32 bg-white/20 rounded-full animate-float"></div>
      <div class="absolute bottom-40 right-20 w-24 h-24 bg-white/10 rounded-full animate-float" style="animation-delay: -2s;"></div>
      <div class="absolute top-1/2 left-1/4 w-16 h-16 bg-white/15 rounded-full animate-float" style="animation-delay: -4s;"></div>
      <div class="absolute bottom-1/3 left-1/3 w-20 h-20 bg-white/10 rounded-full animate-float" style="animation-delay: -6s;"></div>

      <!-- Logo and Brand -->
      <div class="relative z-10 text-center text-white">
        <!-- Calendar Icon -->
        <div class="w-24 h-24 mx-auto mb-6 bg-white/20 backdrop-blur-sm rounded-3xl flex items-center justify-center shadow-soft-lg">
          <svg xmlns="http://www.w3.org/2000/svg" class="w-12 h-12" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
          </svg>
        </div>

        <!-- App Name -->
        <h1 class="font-heading text-4xl font-bold mb-3 drop-shadow-lg">Calendar Todo</h1>

        <!-- Tagline -->
        <p class="text-lg text-white/90 font-light max-w-xs">
          Start organizing your tasks today
        </p>
      </div>

      <!-- Bottom decoration -->
      <div class="absolute bottom-0 left-0 right-0 h-32 bg-gradient-to-t from-black/10 to-transparent"></div>
    </div>

    <!-- Right Form Section -->
    <div class="flex-1 flex items-center justify-center p-8 bg-gray-50 dark:bg-gray-900">
      <div class="w-full max-w-md animate-fade-in">
        <!-- Mobile Logo - Only visible on mobile -->
        <div class="lg:hidden text-center mb-8">
          <div class="w-16 h-16 mx-auto mb-4 bg-gradient-to-br from-[#90EE90] via-[#87CEEB] to-[#DDA0DD] rounded-2xl flex items-center justify-center shadow-soft-lg">
            <svg xmlns="http://www.w3.org/2000/svg" class="w-8 h-8 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
            </svg>
          </div>
          <h1 class="font-heading text-2xl font-bold bg-gradient-to-r from-[#90EE90] to-[#87CEEB] bg-clip-text text-transparent">Calendar Todo</h1>
        </div>

        <!-- Form Card -->
        <div class="bg-white/80 dark:bg-gray-800/80 backdrop-blur-md rounded-3xl shadow-soft-xl p-8 border border-white/20">
          <!-- Header -->
          <div class="mb-8 text-center">
            <h2 class="font-heading text-3xl font-bold text-gray-900 dark:text-white mb-2">
              Create Account
            </h2>
            <p class="text-gray-500 dark:text-gray-400">
              Get started with your free account
            </p>
          </div>

          <!-- Register form -->
          <NForm @submit.prevent="handleSubmit">
            <NSpace vertical :size="24">
              <NAlert v-if="error" type="error" :show-icon="true">
                {{ error }}
              </NAlert>

              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Email Address</label>
                <NInput
                  v-model:value="email"
                  placeholder="you@example.com"
                  :loading="loading"
                  size="large"
                />
              </div>

              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Password</label>
                <NInput
                  v-model:value="password"
                  type="password"
                  placeholder="Min 6 characters"
                  :loading="loading"
                  size="large"
                />
              </div>

              <div>
                <label class="text-sm font-medium text-gray-700 dark:text-gray-300 mb-2 block">Confirm Password</label>
                <NInput
                  v-model:value="confirmPassword"
                  type="password"
                  placeholder="Confirm your password"
                  :loading="loading"
                  size="large"
                />
              </div>

              <NButton
                attr-type="submit"
                :loading="loading"
                block
                size="large"
                class="bg-gradient-to-r from-[#DDA0DD] to-[#87CEEB] text-white border-0 hover:opacity-90 transition-opacity duration-200"
              >
                {{ loading ? 'Creating account...' : 'Create Account' }}
              </NButton>
            </NSpace>
          </NForm>

          <!-- Login link -->
          <p class="mt-8 text-center text-gray-500 dark:text-gray-400">
            Already have an account?
            <router-link
              to="/login"
              class="text-[#87CEEB] hover:text-[#DDA0DD] font-medium transition-colors duration-200 ml-1"
            >
              Sign in
            </router-link>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
