# CalendarTodo Design System

## 1. Concept & Vision

CalendarTodo 是一款融合大脑记忆与日历规划的智能任务管理应用。设计理念是 **"清晰即自由"** — 通过简约的界面、流畅的交互和智能的提醒，帮助用户掌控时间、释放大脑。

视觉风格：Mac 风格的生产力工具，融合 Soft UI 的柔和质感与现代 SaaS 的专业感。

---

## 2. Design Language

### 2.1 Style Direction

**主风格**: Soft UI Evolution
- 比扁平化更有层次感，比拟物化更现代
- 柔和阴影 + 微妙的深度感
- WCAG AA+ 无障碍支持

**辅助风格**: Micro-interactions
- 细腻的微交互反馈
- 响应式动画增强用户体验

### 2.2 Color Palette

| Token | Hex | Usage |
|-------|-----|-------|
| **Primary** | #4F46E5 | 主按钮、主要操作、链接 |
| **Primary Light** | #818CF8 | Hover 状态、次要强调 |
| **Secondary** | #7C3AED | 标签颜色、徽章 |
| **Success** | #10B981 | 完成状态、成功反馈 |
| **Warning** | #F59E0B | 警告状态、待办提醒 |
| **Error** | #EF4444 | 错误状态、删除操作 |
| **Background** | #FFFFFF | 主背景 |
| **Background Alt** | #F9FAFB | 卡片背景、次要区域 |
| **Text Primary** | #111827 | 主要文字 |
| **Text Secondary** | #6B7280 | 次要文字、描述 |
| **Border** | #E5E7EB | 边框、分隔线 |

**深色模式**:
| Token | Hex | Usage |
|-------|-----|-------|
| **Background** | #111827 | 主背景 |
| **Background Alt** | #1F2937 | 卡片背景 |
| **Text Primary** | #F9FAFB | 主要文字 |
| **Text Secondary** | #9CA3AF | 次要文字 |
| **Border** | #374151 | 边框 |

### 2.3 Typography

**字体**: Inter (Google Fonts)

```css
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');
```

**Tailwind 配置**:
```js
fontFamily: {
  sans: ['Inter', 'system-ui', 'sans-serif'],
}
```

**字号系统**:
| Token | Size | Usage |
|-------|------|-------|
| xs | 12px | 标签、次要信息 |
| sm | 14px | 正文辅助、小按钮 |
| base | 16px | 正文（最小移动端） |
| lg | 18px | 页面标题 |
| xl | 20px | 卡片标题 |
| 2xl | 24px | 区块标题 |
| 3xl | 30px | 页面大标题 |

### 2.4 Spacing System

基于 4px 网格：

| Token | Value | Usage |
|-------|-------|-------|
| 1 | 4px | 图标内间距 |
| 2 | 8px | 小元素间距 |
| 3 | 12px | 标签内间距 |
| 4 | 16px | 标准间距 |
| 6 | 24px | 区块间距 |
| 8 | 32px | 大区块间距 |

### 2.5 Motion & Animation

| 类型 | Duration | Easing | Usage |
|------|----------|---------|-------|
| Micro | 50-100ms | ease-out | Hover 反馈 |
| Small | 150-200ms | ease-out | 按钮点击、切换 |
| Medium | 200-300ms | ease-in-out | Modal、展开 |
| Loading | - | animate-spin | 加载指示器 |

**关键原则**:
- 动画用于反馈，不用于装饰
- 支持 `prefers-reduced-motion`
- 使用 `transform` 和 `opacity` 确保性能

### 2.6 Effects & Shadows

**阴影系统**:
| Token | Value | Usage |
|-------|-------|-------|
| sm | 0 1px 2px rgba(0,0,0,0.05) | 输入框、卡片 |
| md | 0 4px 6px rgba(0,0,0,0.1) | 悬浮卡片、Dropdown |
| lg | 0 10px 15px rgba(0,0,0,0.1) | Modal、Toast |

**圆角**:
| Token | Value | Usage |
|-------|-------|-------|
| sm | 4px | 按钮、小元素 |
| md | 8px | 卡片、输入框 |
| lg | 12px | Modal、大卡片 |
| full | 9999px | 头像、标签胶囊 |

---

## 3. Layout & Structure

### 3.1 响应式断点

| Breakpoint | Width | Layout |
|------------|-------|--------|
| mobile | < 768px | 单列，底部导航 |
| tablet | 768px - 1024px | 双栏（侧边栏 + 主内容） |
| desktop | > 1024px | 三栏（侧边栏 + 主内容 + 随身记） |

### 3.2 页面结构

```
┌─────────────────────────────────────────────────────┐
│ Header (固定, h-16)                                  │
├──────────┬──────────────────────────┬────────────────┤
│ Sidebar  │ Main Content            │ Right Panel    │
│ (可选)    │ (flex-1)               │ (可选, w-80)   │
│          │                          │                │
│          │                          │                │
└──────────┴──────────────────────────┴────────────────┘
```

### 3.3 容器宽度

- **Max Container**: max-w-7xl (1280px)
- **内容区域**: px-4 (移动端), px-6 (平板+)

---

## 4. Components

### 4.1 Buttons

**主要按钮**:
```vue
<button class="bg-primary-600 text-white px-4 py-2 rounded-md hover:bg-primary-700 transition-colors duration-200 cursor-pointer">
  主要操作
</button>
```

**次要按钮**:
```vue
<button class="bg-gray-100 text-gray-700 dark:bg-gray-700 dark:text-gray-200 px-4 py-2 rounded-md hover:bg-gray-200 dark:hover:bg-gray-600 transition-colors duration-200 cursor-pointer">
  次要操作
</button>
```

**危险按钮**:
```vue
<button class="bg-red-600 text-white px-4 py-2 rounded-md hover:bg-red-700 transition-colors duration-200 cursor-pointer">
  删除
</button>
```

**幽灵按钮**:
```vue
<button class="text-primary-600 px-4 py-2 rounded-md hover:bg-primary-50 dark:hover:bg-primary-900 transition-colors duration-200 cursor-pointer">
  文字链接
</button>
```

### 4.2 Cards

```vue
<div class="bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 p-4">
  <!-- 内容 -->
</div>
```

### 4.3 Form Inputs

```vue
<input
  type="text"
  class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-primary-500 focus:border-transparent transition-colors duration-200"
/>
```

### 4.4 Modal

```vue
<div class="fixed inset-0 z-50 flex items-center justify-center bg-black bg-opacity-50">
  <div class="bg-white dark:bg-gray-800 rounded-lg shadow-xl w-full max-w-md mx-4">
    <!-- Header -->
    <div class="flex items-center justify-between p-4 border-b border-gray-200 dark:border-gray-700">
      <h3>标题</h3>
      <button aria-label="Close">✕</button>
    </div>
    <!-- Content -->
    <div class="p-4">
      <!-- Body -->
    </div>
  </div>
</div>
```

### 4.5 Task Item

```vue
<div class="flex items-start gap-3 p-3 bg-white dark:bg-gray-800 rounded-lg shadow-sm border border-gray-200 dark:border-gray-700 cursor-pointer hover:shadow-md transition-shadow duration-200">
  <!-- Checkbox -->
  <button class="w-5 h-5 rounded-full border-2 flex-shrink-0" />

  <!-- Content -->
  <div class="flex-1 min-w-0">
    <div class="font-medium">Task Title</div>
    <div class="text-sm text-gray-500">Description</div>
    <!-- Tags & Meta -->
    <div class="flex items-center gap-2 mt-2">
      <span class="px-2 py-0.5 text-xs rounded-full" :style="{ backgroundColor: tag.color + '20', color: tag.color }">
        {{ tag.name }}
      </span>
    </div>
  </div>
</div>
```

### 4.6 Calendar Day Cell

```vue
<div class="min-h-24 p-2 border-b border-r border-gray-200 dark:border-gray-700 cursor-pointer hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors duration-150">
  <div class="text-sm font-medium mb-1" :class="isToday ? 'bg-primary-600 text-white rounded-full w-6 h-6 flex items-center justify-center' : ''">
    {{ day }}
  </div>
  <div class="space-y-1">
    <div v-for="task in tasks" :key="task.id" class="text-xs p-1 rounded truncate bg-primary-100 dark:bg-primary-900 text-primary-600 dark:text-primary-400">
      {{ task.title }}
    </div>
  </div>
</div>
```

---

## 5. Icon Guidelines

**图标库**: Lucide Icons (推荐) 或 Heroicons

**规则**:
- 使用 SVG 图标，禁止使用 Emoji
- 统一尺寸: w-5 h-5 (20px) 或 w-6 h-6 (24px)
- 所有可点击图标按钮添加 `aria-label`

**示例**:
```vue
<!-- 错误 ❌ -->
<button>🎨</button>
<button onClick={() => < />} />

<!-- 正确 ✅ -->
<button aria-label="Edit">
  <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
  </svg>
</button>
```

---

## 6. Accessibility Checklist

### 必须项
- [ ] 颜色对比度 ≥ 4.5:1
- [ ] 所有图片有 alt 属性
- [ ] 表单输入有 label
- [ ] 按钮/链接有可识别的文字或 aria-label
- [ ] 支持键盘导航 (Tab, Enter, Escape)
- [ ] 聚焦状态可见 (focus-visible ring)

### 推荐项
- [ ] 支持 prefers-reduced-motion
- [ ] Loading 状态有视觉反馈
- [ ] 错误消息靠近问题区域
- [ ] 颜色不是唯一的信息载体

---

## 7. Anti-Patterns (避免)

| 问题 | 错误示例 | 正确做法 |
|------|----------|----------|
| Emoji 图标 | `🗑️ 删除` | `<svg>...` + aria-label |
| 无 Hover 反馈 | 卡片无变化 | 添加 shadow 或 border 变化 |
| 布局抖动 | 异步加载无骨架屏 | 使用 skeleton 或 reserved space |
| 过慢动画 | `transition-all duration-1000` | `duration-200` 最大 300ms |
| 触摸目标过小 | 32x32px | 最小 44x44px |
| 深色透明背景 | `bg-white/10` | `bg-white/80` 或更高不透明度 |

---

## 8. Implementation Notes

### Vue 3 + Tailwind CSS

```vue
<script setup lang="ts">
// 使用 Composition API
// 导入类型
// 状态管理使用 Pinia
</script>

<template>
  <!-- 使用 Tailwind 类 -->
  <!-- 深色模式使用 dark: 前缀 -->
  <!-- 始终添加 cursor-pointer 于可交互元素 -->
</template>
```

### 状态颜色

```vue
<!-- Loading -->
<div v-if="isLoading" class="animate-pulse">...</div>

<!-- Error -->
<div v-if="error" class="p-3 text-sm text-red-500 bg-red-100 rounded">
  {{ error }}
</div>

<!-- Empty -->
<div class="text-center py-8 text-gray-500">
  No items yet
</div>
```

---

## 9. 文件结构

```
design-system/
├── MASTER.md           # 本文件 - 全局设计规范
└── pages/
    ├── calendar.md     # 日历页面特定规范
    ├── stats.md        # 统计页面特定规范
    └── notes.md         # 随身记页面特定规范
```
