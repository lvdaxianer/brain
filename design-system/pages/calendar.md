# Calendar Page Design Specification

## 1. Page Overview

日历页面是应用的主视图，采用三栏布局：
- **左侧栏**：标签筛选器 (可选, w-64)
- **主内容区**：日历网格 (flex-1)
- **右侧栏**：随身记面板 (可选, w-80)

## 2. Layout Structure

```
┌─────────────────────────────────────────────────────────────┐
│ Header (固定, h-16, shadow-sm)                             │
├─────────────┬───────────────────────────────┬───────────────┤
│ TagFilter   │ Calendar Grid                 │ Notes Panel  │
│ (w-64)      │ (flex-1)                     │ (w-80)       │
│             │                               │              │
│             │ ┌───┬───┬───┬───┬───┬───┬───┐│              │
│             │ │Sun│Mon│Tue│Wed│Thu│Fri│Sat││              │
│             │ ├───┼───┼───┼───┼───┼───┼───┤│              │
│             │ │   │   │   │   │   │   │   ││              │
│             │ └───┴───┴───┴───┴───┴───┴───┘│              │
└─────────────┴───────────────────────────────┴───────────────┘
```

## 3. Header Specification

### Navigation Controls
- 月份标题：text-xl font-bold
- 导航按钮：p-2 rounded hover:bg-gray-100 dark:hover:bg-gray-700
  - **必须使用 SVG 图标**，禁止使用 ← → 箭头字符
- 视图切换按钮组：bg-gray-100 dark:bg-gray-700 rounded

### Navigation Icons (SVG)
```vue
<!-- Previous Month -->
<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
</svg>

<!-- Next Month -->
<svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
</svg>

<!-- Today indicator (inside calendar cell) -->
<svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
</svg>
```

## 4. Calendar Grid Specification

### Week Day Headers
- 背景：bg-gray-50 dark:bg-gray-700
- 文字：text-sm font-medium text-gray-500 dark:text-gray-400
- 高度：py-2

### Day Cells
- 最小高度：min-h-24 (96px)
- 内边距：p-2
- 边框：border-b border-r border-gray-200 dark:border-gray-700
- Hover 状态：hover:bg-gray-50 dark:hover:bg-gray-700
- 非当月日期：bg-gray-50 dark:bg-gray-900

### Today Indicator
```vue
<!-- 今日日期圆圈 -->
<div class="bg-primary-600 text-white rounded-full w-6 h-6 flex items-center justify-center">
  {{ day }}
</div>
```

### Task Pills in Calendar
- 背景：bg-primary-100 dark:bg-primary-900
- 文字：text-primary-600 dark:text-primary-400
- 已完成：bg-green-100 dark:bg-green-900, text-green-600, line-through
- 字重：text-xs
- 内边距：p-1
- 圆角：rounded
- 溢出：truncate

### More Tasks Indicator
```vue
<div v-if="tasks.length > 3" class="text-xs text-gray-500">
  +{{ tasks.length - 3 }} more
</div>
```

## 5. Animation & Transitions

| 元素 | 动画类型 | 时长 | Easing |
|------|----------|------|--------|
| 导航按钮 hover | background-color | 150ms | ease-out |
| 日历单元格 hover | background-color | 150ms | ease-out |
| 任务完成切换 | opacity | 200ms | ease-in-out |
| 模态框出现 | scale + opacity | 200ms | ease-out |

## 6. Accessibility

- 所有按钮必须有 aria-label
- 日期单元格可通过键盘导航
- 焦点状态：focus-visible:ring-2 focus-visible:ring-primary-500
- 颜色不是唯一信息载体（任务完成用删除线+颜色）

## 7. Component States

### Calendar Day Cell States
| 状态 | 背景色 | 边框 |
|------|--------|------|
| Default | transparent | border-gray-200 |
| Hover | gray-50 | - |
| Today | transparent | - |
| Other Month | gray-50 | - |
| Has Tasks | transparent | - |

### Navigation Button States
| 状态 | 背景色 |
|------|--------|
| Default | transparent |
| Hover | gray-100 dark:gray-700 |
| Active | gray-200 dark:gray-600 |
| Disabled | opacity-50 |

## 8. Color Usage

- Primary: #4F46E5 (日历高亮、任务标签背景)
- Success: #10B981 (已完成任务)
- Background: #F9FAFB (卡片背景、次要区域)
- Text Primary: #111827
- Text Secondary: #6B7280
