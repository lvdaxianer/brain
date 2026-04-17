# Notes Page Design Specification

## 1. Page Overview

随身记页面用于快速记录临时想法，采用单栏布局：
- 顶部：页面标题 + 新建按钮
- 中部：搜索栏
- 主内容：笔记列表

## 2. Layout Structure

```
┌─────────────────────────────────────────────────────────────┐
│ Header (固定, h-16, shadow-sm, sticky top-0 z-10)         │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  Notes                                        [+ New Note] │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ 🔍 Search notes...                          [Search]│   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ What's on your mind?                                │   │
│  │                                                     │   │
│  │                                     [Save]          │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ Note content here...                                 │   │
│  │                                       Apr 17, 2:00 PM│   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ Another note...                                      │   │
│  │                                       Apr 16, 9:30 AM│   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## 3. Header Specification

- 标题：text-2xl font-bold text-gray-900 dark:text-white
- 新建按钮位置：右侧
- Sticky 定位：sticky top-0 z-10

## 4. Editor Specification

### Editor Container
```vue
<div class="bg-gray-50 dark:bg-gray-800 p-4 rounded-lg mb-4 transition-all duration-200">
```

### Textarea
```vue
<textarea
  v-model="newNoteContent"
  placeholder="What's on your mind?"
  rows="4"
  class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md
         bg-white dark:bg-gray-700 text-gray-900 dark:text-white
         placeholder-gray-400 focus:outline-none focus:ring-2
         focus:ring-primary-500 focus:border-transparent
         transition-colors duration-200 mb-3 resize-y"
/>
```

## 5. Search Bar Specification

```vue
<div class="flex gap-2 mb-4">
  <input
    v-model="searchKeyword"
    placeholder="Search notes..."
    @keyup.enter="handleSearch"
    class="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md
           bg-white dark:bg-gray-700 text-gray-900 dark:text-white
           placeholder-gray-400 focus:outline-none focus:ring-2
           focus:ring-primary-500 focus:border-transparent
           transition-colors duration-200"
  />
  <button
    @click="handleSearch"
    class="bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-200
           px-4 py-2 rounded-md hover:bg-gray-200 dark:hover:bg-gray-600
           transition-colors duration-200 cursor-pointer"
  >
    Search
  </button>
</div>
```

## 6. Note Card Specification

```vue
<div
  class="bg-white dark:bg-gray-800 rounded-lg shadow-sm
         border border-gray-200 dark:border-gray-700 p-4
         cursor-pointer hover:shadow-md transition-shadow duration-200"
>
  <div class="whitespace-pre-wrap mb-2 text-gray-900 dark:text-white">
    {{ note.content }}
  </div>
  <div class="flex items-center justify-between text-sm text-gray-500 dark:text-gray-400">
    <span>{{ formatDate(note.createdAt) }}</span>
    <button
      @click.stop="handleDeleteNote(note.id)"
      class="text-red-500 hover:text-red-600 dark:text-red-400
             dark:hover:text-red-300 transition-colors duration-200 cursor-pointer"
    >
      Delete
    </button>
  </div>
</div>
```

## 7. Loading State (Skeleton)

```vue
<div v-if="noteStore.isLoading" class="animate-pulse space-y-3">
  <div class="h-24 bg-gray-200 dark:bg-gray-700 rounded-lg" />
  <div class="h-24 bg-gray-200 dark:bg-gray-700 rounded-lg" />
</div>
```

## 8. Error State

```vue
<div
  v-else-if="noteStore.error"
  class="p-3 text-sm text-red-500 bg-red-100 dark:bg-red-900/20
         dark:text-red-400 rounded-lg"
>
  {{ noteStore.error }}
</div>
```

## 9. Empty State

```vue
<div
  v-if="noteStore.notes.length === 0"
  class="text-center py-8 text-gray-500 dark:text-gray-400"
>
  No notes yet. Create your first note!
</div>
```

## 10. Buttons Specification

### Primary Button
```vue
<button
  class="bg-primary-600 text-white px-4 py-2 rounded-md
         hover:bg-primary-700 dark:hover:bg-primary-500
         transition-colors duration-200 cursor-pointer"
>
```

### Secondary Button
```vue
<button
  class="bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-200
         px-4 py-2 rounded-md hover:bg-gray-200 dark:hover:bg-gray-600
         transition-colors duration-200 cursor-pointer"
>
```

### Danger Button (Delete)
```vue
<button
  class="text-red-500 hover:text-red-600 dark:text-red-400
         dark:hover:text-red-300 transition-colors duration-200 cursor-pointer"
>
```

## 11. Animation & Transitions

| 元素 | 动画类型 | 时长 | Easing |
|------|----------|------|--------|
| Editor 展开/收起 | opacity, max-height | 200ms | ease-out |
| 卡片 hover | shadow | 200ms | ease-out |
| 按钮 hover | background-color | 150ms | ease-out |
| 加载骨架 | opacity pulse | 1500ms | ease-in-out |

## 12. Icons (SVG - Required)

```vue
<!-- Search icon -->
<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
</svg>

<!-- Plus icon for new note -->
<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
</svg>

<!-- Delete icon -->
<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
</svg>
```

## 13. Color Usage

- Primary: #4F46E5 (按钮、焦点状态)
- Error: #EF4444 (删除按钮)
- Background: #FFFFFF
- Background Alt: #F9FAFB (编辑器背景)
- Text Primary: #111827
- Text Secondary: #6B7280
- Border: #E5E7EB

## 14. Accessibility

- 所有按钮必须有 aria-label
- 焦点状态：focus-visible:ring-2 focus-visible:ring-primary-500
- 交互元素：cursor-pointer
- 颜色对比度 ≥ 4.5:1
